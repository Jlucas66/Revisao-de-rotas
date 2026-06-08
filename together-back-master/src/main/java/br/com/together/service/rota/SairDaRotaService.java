package br.com.together.service.rota;

import br.com.together.exception.RegraNegocioException;
import br.com.together.model.*;
import br.com.together.repository.MensagemChatRepository;
import br.com.together.repository.ParticipacaoRotaRepository;
import br.com.together.repository.RotaRepository;
import br.com.together.service.RotaService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Service
public class SairDaRotaService {

    private static final Logger log = LoggerFactory.getLogger(SairDaRotaService.class);

    @Autowired
    private RotaRepository rotaRepository;

    @Autowired
    private ParticipacaoRotaRepository participacaoRotaRepository;

    @Autowired
    private MensagemChatRepository mensagemChatRepository;

    @Autowired
    @Lazy
    private RotaService rotaService;

    @Transactional
    public Map<String, String> sairDaRota(String rotaId) {
        Usuaria usuariaLogada = rotaService.obterUsuariaLogada();
        log.info("Tentativa de saída de rota iniciada | RotaID: {} | UsuariaID: {}", rotaId, usuariaLogada.getId());

        // 1. Validar se a rota existe e está ativa
        Rota rota = rotaRepository.findById(rotaId)
                .orElseThrow(() -> new RegraNegocioException("Não foi possível sair da rota"));

        if (rota.getStatus() != StatusRota.CRIADA && rota.getStatus() != StatusRota.EM_ANDAMENTO) {
            throw new RegraNegocioException("Esta rota não está mais disponível");
        }

        // 2. Validar participação da usuária
        ParticipacaoRota participacao = participacaoRotaRepository.findByRotaAndUsuaria(rota, usuariaLogada)
                .orElseThrow(() -> new RegraNegocioException("Não foi possível sair da rota"));

        // 3. Bloquear Administradora/Criadora
        if (Boolean.TRUE.equals(participacao.getEhAdmin()) || rota.getUsuaria().getId().equals(usuariaLogada.getId())) {
            log.warn("Administradora tentou sair do fluxo voluntário | RotaID: {}", rotaId);
            throw new RegraNegocioException("Administradora não pode sair da rota. Cancele a rota para encerrar sua participação.");
        }

        if (participacao.getStatus() != StatusParticipacao.NO_ROTA) {
            throw new RegraNegocioException("Não foi possível sair da rota");
        }

        // 4. Contagem Determinística ANTES de alterar o status
        long participantesComunsAntes = participacaoRotaRepository.findByRotaAndStatus(rota, StatusParticipacao.NO_ROTA)
                .stream()
                .filter(p -> !Boolean.TRUE.equals(p.getEhAdmin()) && !p.getUsuaria().getId().equals(rota.getUsuaria().getId()))
                .count();

        boolean eraUltima = (participantesComunsAntes <= 1);

        // 5. Efetivar a Saída
        participacao.setStatus(StatusParticipacao.SAIU);
        participacao.setDataSaida(OffsetDateTime.now(ZoneId.of("America/Sao_Paulo")));
        participacaoRotaRepository.save(participacao);

        // 6. Registrar no Chat (Mensagem de Sistema)
        MensagemChat mensagemSistema = new MensagemChat();
        mensagemSistema.setConteudo("A participante " + usuariaLogada.getNome() + " saiu da rota.");
        mensagemSistema.setTipo(TipoMensagem.SISTEMA);
        mensagemSistema.setRota(rota);
        mensagemSistema.setRemetente(null); // Null porque é o sistema que está enviando
        mensagemChatRepository.save(mensagemSistema);

        // 7. Montar Resposta de Acordo com o Contrato
        Map<String, String> response = new HashMap<>();
        response.put("mensagem", "Você saiu da rota");

        if (eraUltima) {
            log.info("Última participante comum saiu. A rota ficou vazia | RotaID: {}", rotaId);
            response.put("aviso", "Você era a última participante desta rota");
            response.put("notificacaoAdministradora", "A administradora foi notificada");
            
            notificarAssincrono(rota, usuariaLogada, true);
        } else {
            notificarAssincrono(rota, usuariaLogada, false);
        }

        return response;
    }

    // Processamento paralelo para não atrasar a resposta da API
    private void notificarAssincrono(Rota rota, Usuaria quemSaiu, boolean ficouVazia) {
        CompletableFuture.runAsync(() -> {
            try {
                // TODO: Chamar o serviço real de Push Notification
                log.info("[NOTIFICAÇÃO-MOCK] Todas informadas que {} saiu da rota {}.", quemSaiu.getNome(), rota.getNome());
                if (ficouVazia) {
                    log.info("[NOTIFICAÇÃO-ADMIN-MOCK] Administradora avisada que a rota {} ficou vazia.", rota.getNome());
                }
            } catch (Exception e) {
                log.error("Erro assíncrono ao notificar saída da rota", e);
            }
        });
    }
}