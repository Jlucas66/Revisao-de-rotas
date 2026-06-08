package br.com.together.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SendMessageRequest(
        @NotBlank(message = "O conteúdo da mensagem é obrigatório")
        @Size(max = 1000, message = "A mensagem não pode ter mais de 1000 caracteres")
        String conteudo
) {}