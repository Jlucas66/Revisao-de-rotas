package br.com.together.request;

import br.com.together.model.TipoInteracaoEnum;
import jakarta.validation.constraints.NotNull;

public record InteracaoRelatoRequest(
        @NotNull
        TipoInteracaoEnum tipoInteracao,
        String motivo  // Opcional: usado em denúncias
) {}
