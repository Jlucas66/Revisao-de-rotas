package br.com.together.dto;

import java.math.BigDecimal;

public record PresencaDTO(
        BigDecimal latitude,
        BigDecimal longitude,
        int quantidade
) {}