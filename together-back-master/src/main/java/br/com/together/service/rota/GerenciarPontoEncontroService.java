package br.com.together.service.rota;

import br.com.together.dto.PontoEncontroDTO;
import br.com.together.exception.RegraNegocioException;
import br.com.together.model.*;
import br.com.together.repository.*;
import br.com.together.request.*;
import br.com.together.service.NotificacaoService;
import br.com.together.service.RotaService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Service
public class GerenciarPontoEncontroService {

    private static final Logger log = LoggerFactory.getLogger(GerenciarPontoEncontroService.class);

    @Autowired private RotaRepository rotaRepository;
    @Autowired private ParticipacaoRotaRepository participacaoRotaRepository;
    @Autowired private MensagemChatRepository mensagemChatRepository;
    @Autowired private NotificacaoService notificacaoService;
    @Lazy @Autowired private RotaService rotaService;

    public PontoEncontroDTO consultarPontoEncontro(String rotaId) {
        Usuaria usuaria = rotaService.obterUsuariaLogada();
        Rota rota = rotaRepository.findById(rotaId).orElseThrow(() -> new RegraNegocioException("Rota não encontrada"));
        validarParticipacaoNaRota(rota, usuaria);
        log.info("Ponto de encontro consultado | RotaID: {} | UsuáriaID: {}", rotaId, usuaria.getId());
        return rota.getPontoEncontro() != null ? new PontoEncontroDTO(rota.getPontoEncontro()) : null;
    }

    @Transactional
    public Map<String, Object> atualizarPontoEncontro(String rotaId, PontoEncontroRequest request) {
        Usuaria usuaria = rotaService.obterUsuariaLogada();
        Rota rota = rotaRepository.findById(rotaId).orElseThrow(() -> new RegraNegocioException("Não foi possível salvar o ponto de encontro"));
        validarPermissaoAdmin(rota, usuaria);

        PontoEncontro ponto = rota.getPontoEncontro() != null ? rota.getPontoEncontro() : new PontoEncontro();
        ponto.setIgualAoInicioDaRota(request.getIgualAoInicioDaRota());

        if (Boolean.TRUE.equals(request.getIgualAoInicioDaRota())) {
            ponto.setLatitude(rota.getOrigemLatitude());
            ponto.setLongitude(rota.getOrigemLongitude());
            ponto.setNomeLocal(rota.getNomeOrigem());
            ponto.setEndereco(null);
        } else {
            if (request.getLatitude() == null || request.getLongitude() == null || request.getNomeLocal() == null) {
                throw new RegraNegocioException("Nenhum local encontrado");
            }
            String nomeSanitizado = request.getNomeLocal().replaceAll("<[^>]*>", "").trim();
            if (nomeSanitizado.isBlank()) throw new RegraNegocioException("Nenhum local encontrado");

            ponto.setLatitude(request.getLatitude());
            ponto.setLongitude(request.getLongitude());
            ponto.setNomeLocal(nomeSanitizado);
            
            if (request.getEndereco() != null) {
                Endereco endereco = ponto.getEndereco() != null ? ponto.getEndereco() : new Endereco();
                mapearEndereco(endereco, request.getEndereco());
                ponto.setEndereco(endereco);
            }
        }

        rota.setPontoEncontro(ponto);
        rotaRepository.save(rota);
        log.info("Ponto de encontro persistido com sucesso | RotaID: {} | Local: {}", rotaId, ponto.getNomeLocal());

        registrarMensagemChat(rota, ponto);
        notificarParticipantes(rota);

        return Map.of("mensagem", "Ponto de encontro atualizado com sucesso", "pontoEncontro", new PontoEncontroDTO(ponto));
    }

    private void validarParticipacaoNaRota(Rota rota, Usuaria usuaria) {
        participacaoRotaRepository.findByRotaAndUsuaria(rota, usuaria)
                .filter(p -> p.getStatus() == StatusParticipacao.NO_ROTA)
                .orElseThrow(() -> new RegraNegocioException("Acesso negado"));
    }

    private void validarPermissaoAdmin(Rota rota, Usuaria usuaria) {
        if (!rota.getUsuaria().getId().equals(usuaria.getId())) {
            participacaoRotaRepository.findByRotaAndUsuaria(rota, usuaria)
                    .filter(p -> Boolean.TRUE.equals(p.getEhAdmin()))
                    .orElseThrow(() -> new RegraNegocioException("Você não tem permissão para editar o ponto de encontro"));
        }
    }

    private void mapearEndereco(Endereco endereco, EnderecoRequest req) {
        endereco.setLogradouro(req.getLogradouro()); endereco.setNumero(req.getNumero());
        endereco.setBairro(req.getBairro()); endereco.setCidade(req.getCidade());
        endereco.setEstado(req.getEstado()); endereco.setPais(req.getPais());
        endereco.setCep(req.getCep());
    }

    private void registrarMensagemChat(Rota rota, PontoEncontro ponto) {
        MensagemChat msg = new MensagemChat();
        msg.setTipo(TipoMensagem.SISTEMA);
        msg.setConteudo("O ponto de encontro foi alterado para: " + ponto.getNomeLocal());
        msg.setRota(rota);
        msg.setMetadata(Map.of("evento", "PONTO_ENCONTRO_ALTERADO", "lat", ponto.getLatitude().toString(), "lon", ponto.getLongitude().toString()));
        mensagemChatRepository.save(msg);
    }

    private void notificarParticipantes(Rota rota) {
        List<ParticipacaoRota> participantes = participacaoRotaRepository.findByRotaAndStatus(rota, StatusParticipacao.NO_ROTA);
        CompletableFuture.runAsync(() -> {
            int notificadasCount = 0;
            for (ParticipacaoRota p : participantes) {
                if (!p.getUsuaria().getId().equals(rota.getUsuaria().getId()) && Boolean.TRUE.equals(p.getNotificacoesAtivas())) {
                    notificacaoService.enviarNotificacao(p.getUsuaria().getId(), "Ponto de Encontro Alterado", "A rota " + rota.getNome() + " tem um novo ponto de encontro.");
                    notificadasCount++;
                }
            }
            log.info("Notificações de alteração do ponto de encontro disparadas | RotaID: {} | Total: {}", rota.getId(), notificadasCount);
        }).exceptionally(ex -> {
            log.error("Erro ao disparar notificações de ponto de encontro | RotaID: {}", rota.getId(), ex);
            return null;
        });
    }
}