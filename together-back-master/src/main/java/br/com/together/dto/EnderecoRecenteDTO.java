package br.com.together.dto;

import java.math.BigDecimal;

public record EnderecoRecenteDTO(
        String id,
        String nome,
        BigDecimal latitude,
        BigDecimal longitude
) {}