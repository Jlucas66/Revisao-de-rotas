package br.com.together.request;

import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.validator.constraints.br.CPF;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;

@Getter
@Setter
public class UsuariaCadastroRequest {
    @NotBlank(message = "O nome é obrigatório")
    private String nome;

    @NotBlank(message = "O CPF é obrigatório")
    @CPF(message = "CPF inválido")
    private String cpf;

    @Email(message = "Email inválido")
    @NotBlank(message = "O email é obrigatório")
    private String email;

    @NotBlank(message = "A senha é obrigatória")
    @Size(min = 8, message = "A senha deve ter pelo menos 8 caracteres")
    private String senha;

    @NotBlank(message = "O telefone é obrigatório")
    private String telefone;

    private String bio;

    private MultipartFile fotoPerfil;

    private Boolean isMulher;

    @NotNull(message = "A data de nascimento é obrigatória")
    private LocalDate dataNascimento;
}
