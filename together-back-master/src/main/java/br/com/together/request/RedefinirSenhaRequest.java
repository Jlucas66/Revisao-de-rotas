package br.com.together.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RedefinirSenhaRequest {
    @NotBlank
    @Email
    private String email;

    @NotBlank
    private String codigo;

    @NotBlank
    @Size(min = 8, message = "A senha deve ter pelo menos 8 caracteres")
    private String novaSenha;

    @NotBlank
    private String confirmacaoSenha;
}
