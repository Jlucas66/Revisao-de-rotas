package br.com.together.dto;

import br.com.together.model.StatusParticipacao;

public record ParticipacaoRotaDTO(
        String mensagem,
        StatusParticipacao statusParticipacao,
        String rotaId
) {}