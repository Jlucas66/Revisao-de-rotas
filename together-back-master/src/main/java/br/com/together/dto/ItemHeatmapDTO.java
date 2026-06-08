package br.com.together.dto;

import br.com.together.model.NivelRiscoEnum;
import br.com.together.model.Relato;
import br.com.together.model.TipoRelatoEnum;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;

public record ItemHeatmapDTO(
        BigDecimal latitude,
        BigDecimal longitude,
        double peso,
        TipoRelatoEnum tipo,
        NivelRiscoEnum nivelRisco,
        String cor,
        String icone
) {
    //construtor para OCCURRENCES com peso calculado dinamicamente
    public static ItemHeatmapDTO deRelato(Relato relato) {
        double peso = calcularPeso(relato.getNivelRisco(), relato.getHorarioOcorrido());
        return new ItemHeatmapDTO(
                relato.getLatitude(),
                relato.getLongitude(),
                arredondar(peso),
                relato.getTipo(),
                relato.getNivelRisco(),
                corPorPeso(peso),
                iconePorPeso(peso)
        );
    }

    //construtor para PRESENCE agregado, sem tipo/risco/cor/ícone
    public static ItemHeatmapDTO dePresenca(BigDecimal latitude, BigDecimal longitude, int peso) {
        return new ItemHeatmapDTO(latitude, longitude, peso, null, null, null, null);
    }

    //cálculo de peso
    private static double calcularPeso(NivelRiscoEnum nivel, OffsetDateTime horarioOcorrido) {
        long horasPassadas = ChronoUnit.HOURS.between(
                horarioOcorrido,
                OffsetDateTime.now(ZoneId.of("America/Sao_Paulo"))
        );
        double pesoTempo = Math.max(0.0, 1.0 - ((double) horasPassadas / janelasHoras(nivel)));
        //pra reações futuras:
        //return Math.min(1.0, pesoTempo * multiplicadorRisco(nivel) * fatorReacoes(relato));
        return pesoTempo * multiplicadorRisco(nivel);
    }

    private static long janelasHoras(NivelRiscoEnum nivel) {
        return switch (nivel) {
            case CRITICO -> 30 * 24L;
            case ALTO    -> 15 * 24L;
            case MEDIO   -> 10 * 24L;
            case BAIXO   ->  3 * 24L;
        };
    }

    private static double multiplicadorRisco(NivelRiscoEnum nivel) {
        return switch (nivel) {
            case CRITICO -> 1.0;
            case ALTO    -> 0.8;
            case MEDIO   -> 0.6;
            case BAIXO   -> 0.4;
        };
    }

    //cor e ícone por peso atual
    private static String corPorPeso(double peso) {
        if (peso >= 0.7)  return "#75000c";
        if (peso >= 0.4)  return "#ff0000";
        if (peso >= 0.15) return "#ff6a00";
        if (peso >  0.0)  return "#ffc508";
        return "#9e9e9e";
    }

    private static String iconePorPeso(double peso) {
        if (peso >= 0.7)  return "ALERTA_CRITICO";
        if (peso >= 0.4)  return "ALERTA_VERMELHO";
        if (peso >= 0.15) return "ALERTA_LARANJA";
        if (peso >  0.0)  return "ALERTA_AMARELO";
        return "ALERTA_ANTIGO";
    }

    private static double arredondar(double valor) {
        return BigDecimal.valueOf(valor)
                .setScale(3, RoundingMode.HALF_UP)
                .doubleValue();
    }
}