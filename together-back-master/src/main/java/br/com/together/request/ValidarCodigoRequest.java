package br.com.together.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ValidarCodigoRequest {
    @NotBlank(message = "O email é obrigatório")
    @Email
    private String email;

    @NotBlank(message = "O código é obrigatório")
    private String codigo;
}
