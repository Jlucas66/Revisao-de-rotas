package br.com.together.dto.response;

import br.com.together.model.StatusRota;

public record IniciarRotaResponse(
        String mensagem,
        String rotaId,
        StatusRota status
) {}