package br.com.together.service.rota;

import br.com.together.dto.*;
import br.com.together.exception.*;
import br.com.together.model.*;
import br.com.together.repository.*;
import br.com.together.request.*;
import br.com.together.service.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ParticipacaoRotaService {

    private static final Logger log = LoggerFactory.getLogger(ParticipacaoRotaService.class);

    @Autowired
    private RotaRepository rotaRepository;

    @Autowired
    private ParticipacaoRotaRepository participacaoRotaRepository;

    @Autowired
    private ConviteRotaRepository conviteRotaRepository;

    @Autowired
    @Lazy
    private RotaService rotaService;

    @Transactional
    public ParticipacaoRotaDTO solicitarParticipacao(String rotaId, SolicitarParticipacaoRequest request) {
        Usuaria usuariaLogada = rotaService.obterUsuariaLogada();

        Rota rota = rotaRepository.findById(rotaId)
                .orElseThrow(() -> new RegraNegocioException("Rota não encontrada"));

        if (rota.getStatus() == StatusRota.CANCELADA || rota.getStatus() == StatusRota.FINALIZADA) {
            throw new RegraNegocioException("Esta rota não está mais disponível");
        }

        if (participacaoRotaRepository.existsByRotaAndUsuaria(rota, usuariaLogada)) {
            throw new RegraNegocioException("Você já participa desta rota");
        }

        ParticipacaoRota participacao = new ParticipacaoRota();
        participacao.setRota(rota);
        participacao.setUsuaria(usuariaLogada);
        participacao.setEhAdmin(false);
        participacao.setNotificacoesAtivas(
                request.getNotificacoesAtivas() != null ? request.getNotificacoesAtivas() : true
        );

        String mensagem;

        switch (rota.getVisibilidade()) {
            case ABERTA -> {
                participacao.setStatus(StatusParticipacao.NO_ROTA);
                mensagem = "Você entrou na rota";
                log.info("Entrada automática em rota | rotaId={} | usuariaId={}", rotaId, usuariaLogada.getId());
            }
            case RESTRITA -> {
                participacao.setStatus(StatusParticipacao.PENDENTE);
                mensagem = "Solicitação enviada para aprovação";
                log.info("Solicitação pendente em rota restrita | rotaId={} | usuariaId={}", rotaId, usuariaLogada.getId());
            }
            case PRIVADA -> {
                ConviteRota convite = conviteRotaRepository
                        .findByRotaAndConvidadaAndStatus(rota, usuariaLogada, StatusConvite.PENDENTE)
                        .orElseThrow(() -> new RegraNegocioException("Esta rota não está mais disponível"));

                convite.setStatus(StatusConvite.ACEITO);
                conviteRotaRepository.save(convite);

                participacao.setStatus(StatusParticipacao.NO_ROTA);
                mensagem = "Você entrou na rota";
                log.info("Entrada via convite em rota privada | rotaId={} | usuariaId={}", rotaId, usuariaLogada.getId());
            }
            default -> throw new RegraNegocioException("Visibilidade da rota inválida");
        }

        participacaoRotaRepository.save(participacao);

        return new ParticipacaoRotaDTO(mensagem, participacao.getStatus(), rotaId);
    }
}