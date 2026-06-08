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

import java.util.List;

@Service
public class ConsultaRotaService {

    private static final Logger log = LoggerFactory.getLogger(ConsultaRotaService.class);

    @Autowired
    private RotaRepository rotaRepository;

    @Autowired
    private ParticipacaoRotaRepository participacaoRotaRepository;

    @Autowired
    @Lazy
    private RotaService rotaService;

    public RotaDTO buscarRotaPorId(String rotaId) {
        Rota rota = rotaRepository.findById(rotaId)
                .orElseThrow(() -> new RegraNegocioException("Rota não encontrada"));

        log.info("Rota consultada | rotaId={}", rotaId);
        return new RotaDTO(rota);
    }

    public List<RotaDTO> buscarMinhasRotasAtivas() {
        Usuaria usuariaLogada = rotaService.obterUsuariaLogada();

        List<Rota> rotas = rotaRepository.findByUsuariaAndStatusIn(
                usuariaLogada,
                List.of(StatusRota.CRIADA, StatusRota.EM_ANDAMENTO)
        );

        log.info("Rotas ativas consultadas | usuariaId={} | total={}", usuariaLogada.getId(), rotas.size());
        return rotas.stream().map(RotaDTO::new).toList();
    }

    public List<RotaDTO> buscarMinhasRotasPassadas() {
        Usuaria usuariaLogada = rotaService.obterUsuariaLogada();

        List<Rota> rotas = rotaRepository.findByUsuariaAndStatusIn(
                usuariaLogada,
                List.of(StatusRota.FINALIZADA, StatusRota.CANCELADA)
        );

        log.info("Rotas passadas consultadas | usuariaId={} | total={}", usuariaLogada.getId(), rotas.size());
        return rotas.stream().map(RotaDTO::new).toList();
    }

    public List<RotaDTO> buscarRotasEmQueEstouParticipando() {
        Usuaria usuariaLogada = rotaService.obterUsuariaLogada();

        List<ParticipacaoRota> participacoes = participacaoRotaRepository
                .findByUsuariaAndStatusAndRota_Status(
                        usuariaLogada,
                        StatusParticipacao.NO_ROTA,
                        StatusRota.EM_ANDAMENTO
                );

        List<RotaDTO> rotas = participacoes.stream()
                .map(p -> new RotaDTO(p.getRota()))
                .toList();

        log.info("Rotas em andamento consultadas | usuariaId={} | total={}", usuariaLogada.getId(), rotas.size());
        return rotas;
    }

    public List<RotaDTO> buscarTodasAsRotasQueParticipo() {
        Usuaria usuariaLogada = rotaService.obterUsuariaLogada();

        List<ParticipacaoRota> participacoes = participacaoRotaRepository
                .findByUsuariaAndStatus(usuariaLogada, StatusParticipacao.NO_ROTA);

        List<RotaDTO> rotas = participacoes.stream()
                .map(p -> new RotaDTO(p.getRota()))
                .toList();

        log.info("Todas as rotas participadas consultadas | usuariaId={} | total={}", usuariaLogada.getId(), rotas.size());
        return rotas;
    }
}