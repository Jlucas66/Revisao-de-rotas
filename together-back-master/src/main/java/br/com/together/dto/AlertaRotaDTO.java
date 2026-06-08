package br.com.together.dto;

import br.com.together.model.TipoRelatoEnum;

public record AlertaRotaDTO(
        TipoRelatoEnum tipo,
        String descricao,
        double distanciaDoTrajeto
) {}