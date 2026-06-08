package br.com.together.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class EnviarSolicitacaoRequest {

    @NotBlank(message = "A destinatária é obrigatória")
    private String destinatariaId;
}