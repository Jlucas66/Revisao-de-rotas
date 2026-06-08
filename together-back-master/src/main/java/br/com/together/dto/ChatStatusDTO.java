package br.com.together.dto;

public record ChatStatusDTO(
        String rotaId,
        boolean arquivado,
        String motivo
) {}