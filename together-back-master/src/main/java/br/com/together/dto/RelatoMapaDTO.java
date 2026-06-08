package br.com.together.dto;

import br.com.together.model.NivelRiscoEnum;
import br.com.together.model.Relato;
import br.com.together.model.TipoRelatoEnum;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record RelatoMapaDTO(
        String id,
        TipoRelatoEnum tipo,
        String descricao,
        BigDecimal latitude,
        BigDecimal longitude,
        OffsetDateTime dataHora,
        NivelRiscoEnum nivelRisco
) {
    public RelatoMapaDTO(Relato relato) {
        this(
                relato.getId(),
                relato.getTipo(),
                relato.getDescricao(),
                relato.getLatitude(),
                relato.getLongitude(),
                relato.getHorarioOcorrido(),
                relato.getNivelRisco()
        );
    }
}