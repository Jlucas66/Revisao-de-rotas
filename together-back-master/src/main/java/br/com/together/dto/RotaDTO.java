package br.com.together.dto;

import br.com.together.model.*;
import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record RotaDTO(
        String id,
        String nome,
        BigDecimal origemLatitude,
        BigDecimal origemLongitude,
        BigDecimal destinoLatitude,
        BigDecimal destinoLongitude,
        String nomeOrigem,
        String nomeDestino,
        OffsetDateTime horarioPartida,
        OffsetDateTime horarioChegada,
        Integer tempoEstimado,
        Double distanciaEstimada,
        VisibilidadeRota visibilidade,
        StatusRota status,
        String criadoraId,
        String criadoraNome,
        PontoEncontroDTO pontoEncontro,
        int totalParticipantes,
        OffsetDateTime criadoEm
) {
    public RotaDTO(Rota rota) {
        this(
                rota.getId(),
                rota.getNome(),
                rota.getOrigemLatitude(),
                rota.getOrigemLongitude(),
                rota.getDestinoLatitude(),
                rota.getDestinoLongitude(),
                rota.getNomeOrigem(),
                rota.getNomeDestino(),
                rota.getHorarioPartida(),
                rota.getHorarioChegada(),
                rota.getTempoEstimado(),
                rota.getDistanciaEstimada(),
                rota.getVisibilidade(),
                rota.getStatus(),
                rota.getUsuaria() != null ? rota.getUsuaria().getId() : null,
                rota.getUsuaria() != null ? rota.getUsuaria().getNome() : null,
                rota.getPontoEncontro() != null ? new PontoEncontroDTO(rota.getPontoEncontro()) : null,
                rota.getParticipacoes() != null
                        ? (int) rota.getParticipacoes().stream()
                        .filter(p -> p.getStatus() == StatusParticipacao.NO_ROTA)
                        .count()
                        : 0,
                rota.getCriadoEm()
        );
    }
}