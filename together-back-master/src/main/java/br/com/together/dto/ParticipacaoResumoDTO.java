package br.com.together.dto;

import br.com.together.model.ParticipacaoRota;
import br.com.together.model.StatusParticipacao;

public record ParticipacaoResumoDTO(
        String participacaoId,
        String usuariaId,
        String nome,
        String fotoPerfil,
        Boolean ehAdmin,
        StatusParticipacao status
) {
    public ParticipacaoResumoDTO(ParticipacaoRota participacao) {
        this(
                participacao.getId(),
                participacao.getUsuaria().getId(),
                participacao.getUsuaria().getNome(),
                participacao.getUsuaria().getFotoPerfil(),
                participacao.getEhAdmin(),
                participacao.getStatus()
        );
    }
}