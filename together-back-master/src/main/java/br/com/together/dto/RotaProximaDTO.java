package br.com.together.dto;

import br.com.together.model.StatusRota;
import br.com.together.model.VisibilidadeRota;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record RotaProximaDTO(
        String id,
        String nome,
        String pontoPartida,
        String pontoEncontro,
        String destino,
        String nomeOrigem,
        String nomeDestino,
        OffsetDateTime horarioPartida,
        Integer tempoEstimado,
        Double distanciaEstimada,
        Double distanciaAteRota,
        Integer numeroParticipantes,
        VisibilidadeRota visibilidade,
        StatusRota status
) {}