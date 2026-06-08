package br.com.together.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ExcluirContaRequest {

    @NotBlank(message = "A senha é obrigatória")
    private String senha;

    private String motivo;
}
