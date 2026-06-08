package br.com.together.request;

import jakarta.validation.constraints.NotNull;

public record AtualizarNotificacaoRotaRequest(

        @NotNull(message = "O campo notificacoesAtivas é obrigatório")
        Boolean notificacoesAtivas

) {
}