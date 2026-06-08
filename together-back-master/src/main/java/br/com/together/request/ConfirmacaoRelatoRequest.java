package br.com.together.request;

import jakarta.validation.constraints.NotBlank;

public record ConfirmacaoRelatoRequest(
        @NotBlank(message = "Tipo de confirmação é obrigatório")
        String tipo
) {}
