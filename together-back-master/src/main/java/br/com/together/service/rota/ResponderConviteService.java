package br.com.together.service.rota;

import br.com.together.dto.ConviteDetalheDTO;
import br.com.together.exception.RegraNegocioException;
import br.com.together.model.*;
import br.com.together.repository.*;
import br.com.together.service.NotificacaoService;
import br.com.together.service.RotaService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.Map;

@Service
public class ResponderConviteService {

    private static final Logger log = LoggerFactory.getLogger(ResponderConviteService.class);

    @Autowired private ConviteRotaRepository conviteRotaRepository;
    @Autowired private ParticipacaoRotaRepository participacaoRotaRepository;
    @Autowired private NotificacaoService notificacaoService;
    @Lazy @Autowired private RotaService rotaService;
    
    // Injeção de si mesmo para chamadas isoladas (evita falha de proxy do Spring)
    @Lazy @Autowired private ResponderConviteService self;

    @Transactional
    public ConviteDetalheDTO consultarConvite(String inviteId) {
        ConviteRota convite = buscarEValidarConvite(inviteId);
        Rota rota = convite.getRota();
        PontoEncontro pe = rota.getPontoEncontro();
        
        log.info("Convite consultado | ConviteID: {} | RotaID: {} | UsuáriaID: {}", inviteId, rota.getId(), convite.getConvidada().getId());

        // Fallback: Se não existe ponto, assume o início da rota
        ConviteDetalheDTO.PontoEncontroConviteDTO peDTO;
        if (pe == null || Boolean.TRUE.equals(pe.getIgualAoInicioDaRota())) {
            peDTO = new ConviteDetalheDTO.PontoEncontroConviteDTO(
                    rota.getNomeOrigem(), rota.getOrigemLatitude(), rota.getOrigemLongitude(),
                    null, true, rota.getCriadoEm()
            );
        } else {
            String endCompleto = pe.getEndereco() != null ? pe.getEndereco().getLogradouro() + ", " + pe.getEndereco().getBairro() : null;
            peDTO = new ConviteDetalheDTO.PontoEncontroConviteDTO(pe.getNomeLocal(), pe.getLatitude(), pe.getLongitude(), endCompleto, false, pe.getAtualizadoEm());
        }

        return new ConviteDetalheDTO(
                convite.getId(), rota.getId(), convite.getStatus().name(), rota.getNome(), rota.getNomeOrigem(), rota.getNomeDestino(), 
                rota.getHorarioPartida(), rota.getTempoEstimado(), rota.getDistanciaEstimada(), peDTO, convite.getExpiraEm()
        );
    }

    @Transactional
    public Map<String, Object> aceitarConvite(String inviteId) {
        ConviteRota convite = buscarEValidarConvite(inviteId);
        Rota rota = convite.getRota();

        if (rota.getStatus() != StatusRota.CRIADA && rota.getStatus() != StatusRota.EM_ANDAMENTO) {
            log.warn("Falha ao aceitar convite - rota indisponível | ConviteID: {} | Status: {}", inviteId, rota.getStatus());
            throw new RegraNegocioException("Esta rota não está mais disponível");
        }

        int qtdParticipantes = participacaoRotaRepository.countByRotaAndStatus(rota, StatusParticipacao.NO_ROTA);
        if (rota.getLimiteParticipantes() != null && qtdParticipantes >= rota.getLimiteParticipantes()) {
            log.warn("Falha ao aceitar convite - rota cheia | ConviteID: {} | Limite: {} | Atual: {}", inviteId, rota.getLimiteParticipantes(), qtdParticipantes);
            throw new RegraNegocioException("Esta rota está cheia");
        }

        convite.setStatus(StatusConvite.ACEITO);
        convite.setRespondidoEm(OffsetDateTime.now(ZoneId.of("America/Sao_Paulo")));
        conviteRotaRepository.save(convite);

        ParticipacaoRota participacao = participacaoRotaRepository.findByRotaAndUsuaria(rota, convite.getConvidada()).orElse(new ParticipacaoRota());
        participacao.setRota(rota);
        participacao.setUsuaria(convite.getConvidada());
        participacao.setStatus(StatusParticipacao.NO_ROTA);
        participacao.setEhAdmin(false); // Impede escalonamento de privilégio
        participacao.setConfirmouPontoEncontro(true);
        participacao.setConfirmouPontoEncontroEm(OffsetDateTime.now(ZoneId.of("America/Sao_Paulo")));
        participacao.setNotificacoesAtivas(true);
        participacaoRotaRepository.save(participacao);

        notificacaoService.enviarNotificacao(rota.getUsuaria().getId(), "Convite Aceito", convite.getConvidada().getNome() + " aceitou o seu convite!");
        log.info("Convite aceito | ConviteID: {} | RotaID: {} | UsuáriaID: {}", convite.getId(), rota.getId(), convite.getConvidada().getId());
        return Map.of("mensagem", "Você entrou na rota", "statusConvite", "ACEITO", "statusParticipacao", "NO_ROTA", "confirmacaoPontoEncontro", true);
    }

    @Transactional
    public Map<String, Object> recusarConvite(String inviteId) {
        ConviteRota convite = buscarEValidarConvite(inviteId);
        convite.setStatus(StatusConvite.RECUSADO);
        convite.setRespondidoEm(OffsetDateTime.now(ZoneId.of("America/Sao_Paulo")));
        conviteRotaRepository.save(convite);

        notificacaoService.enviarNotificacao(convite.getRota().getUsuaria().getId(), "Convite Recusado", convite.getConvidada().getNome() + " recusou o convite.");
        log.info("Convite recusado | ConviteID: {} | RotaID: {} | UsuáriaID: {}", convite.getId(), convite.getRota().getId(), convite.getConvidada().getId());
        return Map.of("mensagem", "Convite recusado", "statusConvite", "RECUSADO");
    }

    private ConviteRota buscarEValidarConvite(String inviteId) {
        Usuaria usuariaLogada = rotaService.obterUsuariaLogada();
        ConviteRota convite = conviteRotaRepository.findByIdAndConvidada(inviteId, usuariaLogada)
                .orElseThrow(() -> new RegraNegocioException("Convite não encontrado ou não pertence a você"));

        if (convite.getStatus() != StatusConvite.PENDENTE) {
            throw new RegraNegocioException("Este convite já foi respondido");
        }

        // Expiração Lazy (Preguiçosa)
        if (convite.getExpiraEm() != null && OffsetDateTime.now(ZoneId.of("America/Sao_Paulo")).isAfter(convite.getExpiraEm())) {
            self.registrarExpiracaoIsolada(convite); // Grava a expiração isoladamente
            throw new RegraNegocioException("Este convite expirou");
        }
        return convite;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void registrarExpiracaoIsolada(ConviteRota convite) {
        convite.setStatus(StatusConvite.EXPIRADO);
        conviteRotaRepository.save(convite);
        log.info("Convite expirado | ConviteID: {} | RotaID: {} | ExpiraEm: {}", convite.getId(), convite.getRota().getId(), convite.getExpiraEm());
        notificacaoService.enviarNotificacao(convite.getRota().getUsuaria().getId(), "Convite Expirado", "O convite de " + convite.getConvidada().getNome() + " expirou.");
    }
}