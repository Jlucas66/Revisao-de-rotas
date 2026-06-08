package br.com.together.service.rota;

import br.com.together.dto.RotaSeguraDTO;
import br.com.together.exception.RegraNegocioException;
import br.com.together.model.*;
import br.com.together.repository.RotaPlanejadaRepository;
import br.com.together.request.PlanejarRotaSeguraRequest;
import br.com.together.service.EnderecoRecenteService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RotaPlanejadaService {

    private static final Logger log = LoggerFactory.getLogger(RotaPlanejadaService.class);

    @Autowired
    private RotaPlanejadaRepository rotaPlanejadaRepository;

    @Autowired
    private EnderecoRecenteService enderecoRecenteService;

    private final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule());

    public RotaPlanejada salvar(RotaSeguraDTO dto,
                                PlanejarRotaSeguraRequest request,
                                Usuaria usuaria) {
        RotaPlanejada planejada = new RotaPlanejada();
        planejada.setUsuaria(usuaria);

        planejada.setOrigemLatitude(request.getOrigem().getLatitude());
        planejada.setOrigemLongitude(request.getOrigem().getLongitude());
        planejada.setNomeOrigem(request.getOrigem().getEndereco());

        planejada.setDestinoLatitude(request.getDestino().getLatitude());
        planejada.setDestinoLongitude(request.getDestino().getLongitude());
        planejada.setNomeDestino(request.getDestino().getEndereco());

        planejada.setNome(dto.nome());
        planejada.setPontuacaoSeguranca(dto.pontuacaoSeguranca());
        planejada.setNivelSeguranca(NivelSeguranca.valueOf(dto.nivelSeguranca()));
        planejada.setPreferencia(dto.preferencia());
        planejada.setTempoEstimado(dto.tempoEstimado());
        planejada.setDistanciaEstimada(dto.distanciaEstimada());
        planejada.setPolyline(dto.polyline());

        try {
            planejada.setAlertasJson(objectMapper.writeValueAsString(dto.alertas()));
            planejada.setRecomendacoesJson(objectMapper.writeValueAsString(dto.recomendacoes()));
        } catch (JsonProcessingException e) {
            log.warn("Erro ao serializar alertas/recomendações | erro={}", e.getMessage());
            planejada.setAlertasJson("[]");
            planejada.setRecomendacoesJson("[]");
        }

        RotaPlanejada salva = rotaPlanejadaRepository.save(planejada);
        log.info("Rota planejada salva | id={} | usuaria={}", salva.getId(), usuaria.getId());

        enderecoRecenteService.registrarEnderecoRecente(
                usuaria,
                planejada.getNomeDestino(),
                planejada.getDestinoLatitude(),
                planejada.getDestinoLongitude()
        );

        return salva;
    }

    public List<RotaPlanejada> listarPendentes(String usuariaId) {
        return rotaPlanejadaRepository
                .findByUsuariaIdAndStatusOrderByCriadaEmDesc(usuariaId, StatusRotaPlanejada.PENDENTE);
    }

    public RotaPlanejada buscarPendentePorId(String rotaPlanejadaId, String usuariaId) {
        return rotaPlanejadaRepository
                .findByIdAndUsuariaIdAndStatus(rotaPlanejadaId, usuariaId, StatusRotaPlanejada.PENDENTE)
                .orElseThrow(() -> new RegraNegocioException("Rota planejada não encontrada ou já iniciada"));
    }

    public void marcarComoIniciada(RotaPlanejada planejada) {
        planejada.setStatus(StatusRotaPlanejada.INICIADA);
        rotaPlanejadaRepository.save(planejada);
        log.info("Rota planejada marcada como iniciada | id={}", planejada.getId());
    }
}