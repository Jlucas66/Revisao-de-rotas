package br.com.together.service;

import br.com.together.dto.*;
import br.com.together.exception.*;
import br.com.together.model.*;
import br.com.together.repository.*;
import br.com.together.request.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatService {

    private static final Set<StatusRota> STATUS_ARQUIVADO = Set.of(
            StatusRota.CANCELADA,
            StatusRota.FINALIZADA
    );

    private static final int TAMANHO_MAXIMO_MENSAGEM = 1000;

    private final MensagemChatRepository mensagemChatRepository;
    private final RotaRepository rotaRepository;
    private final ParticipacaoRotaRepository participacaoRotaRepository;
    //private final NotificacaoService notificacaoService; TODO: Injetar o NotificacaoService

    @Transactional(readOnly = true)
    public Page<ChatMessageDTO> listarMensagens(String rotaId, Usuaria usuaria, int page, int size) {
        log.info("Consulta de histórico do chat: rotaId={}, usuariaId={}, page={}, size={}",
                rotaId, usuaria.getId(), page, size);

        Rota rota = buscarRotaOuLancar(rotaId);
        validarParticipacao(rota, usuaria);

        Page<MensagemChat> mensagens = mensagemChatRepository
                .findByRotaIdOrderByDataEnvioAsc(rotaId, PageRequest.of(page, size));

        log.info("Histórico retornado: rotaId={}, totalElements={}", rotaId, mensagens.getTotalElements());
        return mensagens.map(ChatMessageDTO::from);
    }

    @Transactional
    public ChatMessageDTO enviarMensagem(String rotaId, Usuaria remetente, SendMessageRequest request) {
        log.info("Envio de mensagem: rotaId={}, remetenteId={}", rotaId, remetente.getId());

        Rota rota = buscarRotaOuLancar(rotaId);
        validarParticipacaoAtiva(rota, remetente);
        validarChatAberto(rota);

        MensagemChat mensagem = new MensagemChat();
        mensagem.setRota(rota);
        mensagem.setRemetente(remetente);
        mensagem.setConteudo(request.conteudo());
        mensagem.setTipo(TipoMensagem.TEXTO);

        MensagemChat salva = mensagemChatRepository.save(mensagem);
        log.info("Mensagem persistida: id={}, rotaId={}", salva.getId(), rotaId);

        notificarParticipantesAsync(rota, remetente, salva);

        return ChatMessageDTO.from(salva);
    }

    @Transactional(readOnly = true)
    public ChatStatusDTO consultarStatus(String rotaId, Usuaria usuaria) {
        log.info("Consulta de status do chat: rotaId={}, usuariaId={}", rotaId, usuaria.getId());

        Rota rota = buscarRotaOuLancar(rotaId);
        validarParticipacao(rota, usuaria);

        boolean arquivado = STATUS_ARQUIVADO.contains(rota.getStatus());
        String motivo = arquivado ? rota.getStatus().name() : null;

        return new ChatStatusDTO(rotaId, arquivado, motivo);
    }

    //Mensagens automáticas do sistema
    @Transactional
    public void publicarMensagemSistema(Rota rota, EventoChat evento, String conteudo,
                                        Map<String, String> extras) {
        log.info("Mensagem automática do sistema: rotaId={}, evento={}", rota.getId(), evento);

        Map<String, String> metadata = new java.util.HashMap<>();
        metadata.put("evento", evento.name());
        if (extras != null) {
            metadata.putAll(extras);
        }

        MensagemChat mensagem = new MensagemChat();
        mensagem.setRota(rota);
        mensagem.setRemetente(null); //mensagem do sistema não tem remetente
        mensagem.setConteudo(conteudo);
        mensagem.setTipo(TipoMensagem.SISTEMA);
        mensagem.setMetadata(metadata);

        mensagemChatRepository.save(mensagem);
        log.info("Mensagem de sistema persistida: rotaId={}, evento={}", rota.getId(), evento);
    }

    @Transactional
    public void publicarMensagemSistema(Rota rota, EventoChat evento, String conteudo) {
        publicarMensagemSistema(rota, evento, conteudo, null);
    }

    private Rota buscarRotaOuLancar(String rotaId) {
        return rotaRepository.findById(rotaId)
                .orElseThrow(() -> {
                    log.warn("Rota não encontrada: rotaId={}", rotaId);
                    return new RotaNaoEncontradaException("Rota não encontrada");
                });
    }

    private void validarParticipacao(Rota rota, Usuaria usuaria) {
        boolean participa = participacaoRotaRepository
                .existsByRotaIdAndUsuariaId(rota.getId(), usuaria.getId());

        if (!participa) {
            log.warn("Tentativa de acesso não autorizado ao chat: rotaId={}, usuariaId={}",
                    rota.getId(), usuaria.getId());
            throw new ParticipacaoNaoEncontradaException("Você não tem permissão para acessar este chat");
        }
    }

    private void validarParticipacaoAtiva(Rota rota, Usuaria usuaria) {
        boolean participaAtiva = participacaoRotaRepository
                .existsByRotaIdAndUsuariaIdAndStatus(rota.getId(), usuaria.getId(), StatusParticipacao.NO_ROTA);

        if (!participaAtiva) {
            log.warn("Tentativa de envio sem participação ativa: rotaId={}, usuariaId={}",
                    rota.getId(), usuaria.getId());
            throw new ParticipacaoNaoEncontradaException("Você não tem permissão para acessar este chat");
        }
    }

    private void validarChatAberto(Rota rota) {
        if (STATUS_ARQUIVADO.contains(rota.getStatus())) {
            log.info("Tentativa de envio em chat arquivado: rotaId={}, status={}",
                    rota.getId(), rota.getStatus());
            throw new ChatArquivadoException("Esta rota foi encerrada");
        }
    }

    @Async
    protected void notificarParticipantesAsync(Rota rota, Usuaria remetente, MensagemChat mensagem) {
        try {
            List<ParticipacaoRota> participantes = participacaoRotaRepository
                    .findByRotaIdAndStatusAndNotificacoesAtivasTrue(rota.getId(), StatusParticipacao.NO_ROTA);

            participantes.stream()
                    .filter(p -> !p.getUsuaria().getId().equals(remetente.getId()))
                    .forEach(p -> {
                        try {
                            //TODO: lançar a notificação
                            //notificacaoService.notificarNovaMensagem(p.getUsuaria(), rota, mensagem);
                        } catch (Exception e) {
                            log.warn("Falha ao notificar usuária: usuariaId={}, rotaId={}, erro={}",
                                    p.getUsuaria().getId(), rota.getId(), e.getMessage());
                        }
                    });
        } catch (Exception e) {
            log.error("Falha no processamento de notificações: rotaId={}, erro={}", rota.getId(), e.getMessage());
        }
    }
}