package br.com.together.dto;

import br.com.together.model.NivelRiscoEnum;
import br.com.together.model.NivelConfiancaEnum;
import br.com.together.model.Relato;
import br.com.together.model.TipoRelatoEnum;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record RelatoDetalheDTO(
        String id,
        TipoRelatoEnum tipo,
        String descricao,
        BigDecimal latitude,
        BigDecimal longitude,
        OffsetDateTime horarioOcorrido,
        OffsetDateTime horarioEnvio,
        NivelRiscoEnum nivelRisco,
        boolean isAntigo,
        long confirmacoes,
        long denuncias,
        NivelConfiancaEnum nivelConfianca
) {
    public RelatoDetalheDTO(Relato relato, boolean isAntigo, long confirmacoes, long denuncias, NivelConfiancaEnum nivelConfianca) {
        this(
                relato.getId(),
                relato.getTipo(),
                relato.getDescricao(),
                relato.getLatitude(),
                relato.getLongitude(),
                relato.getHorarioOcorrido(),
                relato.getHorarioEnvio(),
                relato.getNivelRisco(),
                isAntigo,
                confirmacoes,
                denuncias,
                nivelConfianca
        );
    }
}