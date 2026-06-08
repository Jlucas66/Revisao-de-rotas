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

import java.time.OffsetDateTime;
import java.time.ZoneId;

@Service
public class CancelarRotaService {

    private static final Logger log = LoggerFactory.getLogger(CancelarRotaService.class);
    private static final ZoneId FUSO_BRASILIA = ZoneId.of("America/Sao_Paulo");

    @Autowired
    private RotaRepository rotaRepository;

    @Autowired
    private ParticipacaoRotaRepository participacaoRotaRepository;

    @Autowired
    @Lazy
    private RotaService rotaService;

    @Transactional
    public void cancelarRota(String rotaId) {
        Usuaria usuariaLogada = rotaService.obterUsuariaLogada();

        Rota rota = rotaRepository.findById(rotaId)
                .orElseThrow(() -> new RegraNegocioException("Rota não encontrada"));

        ParticipacaoRota participacao = participacaoRotaRepository
                .findByRotaAndUsuaria(rota, usuariaLogada)
                .orElseThrow(() -> new RegraNegocioException("Não foi possível cancelar a rota"));

        if (!participacao.getEhAdmin()) {
            log.warn("Tentativa de cancelamento por não-admin | rotaId={} | usuariaId={}", rotaId, usuariaLogada.getId());
            throw new RegraNegocioException("Não foi possível cancelar a rota");
        }

        if (rota.getStatus() == StatusRota.CANCELADA || rota.getStatus() == StatusRota.FINALIZADA) {
            throw new RegraNegocioException("Não foi possível cancelar a rota");
        }

        rota.setStatus(StatusRota.CANCELADA);
        rota.setCanceladaEm(OffsetDateTime.now(FUSO_BRASILIA));
        rota.setCanceladaPorId(usuariaLogada.getId());
        rotaRepository.save(rota);

        log.info("Rota cancelada | rotaId={} | usuariaId={}", rotaId, usuariaLogada.getId());
    }

    @Transactional
    public void iniciarRota(String rotaId) {
        Usuaria usuariaLogada = rotaService.obterUsuariaLogada();

        Rota rota = rotaRepository.findById(rotaId)
                .orElseThrow(() -> new RegraNegocioException("Rota não encontrada"));

        ParticipacaoRota participacao = participacaoRotaRepository
                .findByRotaAndUsuaria(rota, usuariaLogada)
                .orElseThrow(() -> new RegraNegocioException("Não foi possível iniciar a rota"));

        if (!participacao.getEhAdmin()) {
            log.warn("Tentativa de iniciar rota por não-admin | rotaId={} | usuariaId={}", rotaId, usuariaLogada.getId());
            throw new RegraNegocioException("Não foi possível iniciar a rota");
        }

        if (rota.getStatus() != StatusRota.CRIADA) {
            throw new RegraNegocioException("Não foi possível iniciar a rota");
        }

        rota.setStatus(StatusRota.EM_ANDAMENTO);
        rotaRepository.save(rota);

        log.info("Rota iniciada | rotaId={} | usuariaId={}", rotaId, usuariaLogada.getId());
    }

    @Transactional
    public void finalizarRota(String rotaId) {
        Usuaria usuariaLogada = rotaService.obterUsuariaLogada();

        Rota rota = rotaRepository.findById(rotaId)
                .orElseThrow(() -> new RegraNegocioException("Rota não encontrada"));

        ParticipacaoRota participacao = participacaoRotaRepository
                .findByRotaAndUsuaria(rota, usuariaLogada)
                .orElseThrow(() -> new RegraNegocioException("Não foi possível finalizar a rota"));

        if (!participacao.getEhAdmin()) {
            log.warn("Tentativa de finalizar rota por não-admin | rotaId={} | usuariaId={}", rotaId, usuariaLogada.getId());
            throw new RegraNegocioException("Não foi possível finalizar a rota");
        }

        if (rota.getStatus() != StatusRota.EM_ANDAMENTO) {
            throw new RegraNegocioException("Não foi possível finalizar a rota");
        }

        rota.setStatus(StatusRota.FINALIZADA);
        rotaRepository.save(rota);

        log.info("Rota finalizada | rotaId={} | usuariaId={}", rotaId, usuariaLogada.getId());
    }
}