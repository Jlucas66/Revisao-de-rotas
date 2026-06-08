package br.com.together.dto;

import br.com.together.model.NivelSeguranca;
import br.com.together.model.PreferenciaRota;
import br.com.together.model.RotaPlanejada;
import br.com.together.model.StatusRotaPlanejada;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record RotaPlanejadaDTO(
        String id,
        String nome,
        BigDecimal origemLatitude,
        BigDecimal origemLongitude,
        String nomeOrigem,
        BigDecimal destinoLatitude,
        BigDecimal destinoLongitude,
        String nomeDestino,
        NivelSeguranca nivelSeguranca,
        Integer pontuacaoSeguranca,
        PreferenciaRota preferencia,
        Integer tempoEstimado,
        Double distanciaEstimada,
        String polyline,
        StatusRotaPlanejada status,
        OffsetDateTime criadaEm,
        OffsetDateTime expiraEm,
        String idUsuaria,
        String nomeUsuaria
) {
    public RotaPlanejadaDTO(RotaPlanejada rota) {
        this(
                rota.getId(),
                rota.getNome(),
                rota.getOrigemLatitude(),
                rota.getOrigemLongitude(),
                rota.getNomeOrigem(),
                rota.getDestinoLatitude(),
                rota.getDestinoLongitude(),
                rota.getNomeDestino(),
                rota.getNivelSeguranca(),
                rota.getPontuacaoSeguranca(),
                rota.getPreferencia(),
                rota.getTempoEstimado(),
                rota.getDistanciaEstimada(),
                rota.getPolyline(),
                rota.getStatus(),
                rota.getCriadaEm(),
                rota.getExpiraEm(),
                rota.getUsuaria().getId(),
                rota.getUsuaria().getNome()
        );
    }
}