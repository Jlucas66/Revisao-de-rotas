package br.com.together.dto;

import br.com.together.model.NivelRiscoEnum;
import br.com.together.model.Relato;
import br.com.together.model.TipoRelatoEnum;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record RelatoDTO(
        String id,
        String descricao,
        BigDecimal latitude,
        BigDecimal longitude,
        OffsetDateTime horarioOcorrido,
        OffsetDateTime horarioEnvio,
        TipoRelatoEnum tipo,
        NivelRiscoEnum nivelRisco,
        String usuariaId,
        EnderecoDTO endereco
) {
    public RelatoDTO(Relato relato) {
        this(
                relato.getId(),
                relato.getDescricao(),
                relato.getLatitude(),
                relato.getLongitude(),
                relato.getHorarioOcorrido(),
                relato.getHorarioEnvio(),
                relato.getTipo(),
                relato.getNivelRisco(),
                relato.getUsuaria().getId(),
                new EnderecoDTO(relato.getEndereco())
        );
    }
}