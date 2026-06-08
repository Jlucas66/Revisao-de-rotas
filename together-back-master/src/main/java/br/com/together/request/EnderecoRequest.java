package br.com.together.request;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EnderecoRequest {

    @NotBlank(message = "O logradouro (avenida / rua) é obrigatório")
    @Size(min = 3, max = 190, message = "O logradouro deve possuir entre 3 e 190 caracteres")
    private String logradouro;

    @Size(max = 20, message = "O número deve possuir no máximo 20 caracteres")
    private String numero;

    @NotBlank(message = "O bairro é obrigatório")
    @Size(min = 2, max = 100, message = "O bairro deve possuir entre 2 e 100 caracteres")
    private String bairro;

    @NotBlank(message = "A cidade é obrigatória")
    @Size(min = 2, max = 100, message = "A cidade deve possuir entre 2 e 100 caracteres")
    private String cidade;

    @NotBlank(message = "O estado é obrigatório")
    @Size(min = 2, max = 50, message = "O estado deve possuir entre 2 e 50 caracteres")
    private String estado;

    @NotBlank(message = "O país é obrigatório")
    @Size(min = 2, max = 50, message = "O país deve possuir entre 2 e 50 caracteres")
    private String pais;

    @Pattern(
            regexp = "^\\d{5}-?\\d{3}$",
            message = "CEP inválido"
    )
    private String cep;
}