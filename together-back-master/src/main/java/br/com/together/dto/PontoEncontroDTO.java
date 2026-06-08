package br.com.together.dto;

import br.com.together.model.PontoEncontro;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record PontoEncontroDTO(
        String id,
        Boolean igualAoInicioDaRota,
        String nomeLocal,
        BigDecimal latitude,
        BigDecimal longitude,
        EnderecoDTO endereco,
        OffsetDateTime criadoEm,
        OffsetDateTime atualizadoEm
) {
    public PontoEncontroDTO(PontoEncontro pe) {
        this(pe.getId(), pe.getIgualAoInicioDaRota(), pe.getNomeLocal(), pe.getLatitude(), pe.getLongitude(),
             pe.getEndereco() != null ? new EnderecoDTO(pe.getEndereco()) : null, pe.getCriadoEm(), pe.getAtualizadoEm());
    }
}