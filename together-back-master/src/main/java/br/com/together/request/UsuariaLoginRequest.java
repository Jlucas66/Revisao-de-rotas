package br.com.together.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UsuariaLoginRequest {
    @NotBlank(message = "O login é obrigatório")
    private String login; //email (mas pode ser email ou cpf)

    @NotBlank(message = "A senha é obrigatória")
    private String senha;
}
