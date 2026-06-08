package br.com.together.model;

public record RotaTrajeto(
        double distanciaKm,
        int duracaoMinutos,
        String polyline
) {}