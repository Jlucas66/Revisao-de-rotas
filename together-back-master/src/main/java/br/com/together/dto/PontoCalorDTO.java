package br.com.together.dto;

import java.math.BigDecimal;

public record PontoCalorDTO(
        BigDecimal latitude,
        BigDecimal longitude,
        int peso
) {}