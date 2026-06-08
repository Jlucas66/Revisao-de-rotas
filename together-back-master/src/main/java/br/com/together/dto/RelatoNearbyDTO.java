package br.com.together.dto;

import br.com.together.model.NivelRiscoEnum;
import br.com.together.model.NivelConfiancaEnum;
import br.com.together.model.Relato;
import br.com.together.model.TipoRelatoEnum;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;

public record RelatoNearbyDTO(
        String id,
        TipoRelatoEnum tipo,
        String descricao,
        BigDecimal latitude,
        BigDecimal longitude,
        OffsetDateTime horarioOcorrido,
        OffsetDateTime horarioEnvio,
        double distanciaMetros,
        NivelRiscoEnum nivelRisco,
        long quantidadeConfirmacoes,
        long quantidadeDenuncias,
        NivelConfiancaEnum nivelConfianca,
        boolean isAntigo
) {
    public RelatoNearbyDTO(Relato relato, double distanciaMetros, boolean isAntigo, long confirmacoes, long denuncias, NivelConfiancaEnum nivelConfianca) {
        this(
                relato.getId(),
                relato.getTipo(),
                relato.getDescricao(),
                relato.getLatitude(),
                relato.getLongitude(),
                relato.getHorarioOcorrido(),
                relato.getHorarioEnvio(),
                arredondar(distanciaMetros),
                relato.getNivelRisco(),
                confirmacoes,
                denuncias,
                nivelConfianca,
                isAntigo
        );
    }

    private static double arredondar(double valor) {
        return BigDecimal.valueOf(valor)
                .setScale(1, RoundingMode.HALF_UP)
                .doubleValue();
    }
}