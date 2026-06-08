package br.com.together.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

@Getter
@Setter
public class PontoEncontroRequest {

    //@NotNull(message = "Informe se o ponto de encontro é igual ao início da rota")
    private Boolean igualAoInicioDaRota;

    @Size(min = 3, max = 100, message = "O nome do local deve possuir entre 3 e 100 caracteres")
    private String nomeLocal;

    @DecimalMin(value = "-90.0", message = "Latitude do ponto de encontro inválida")
    @DecimalMax(value = "90.0", message = "Latitude do ponto de encontro inválida")
    private BigDecimal latitude;

    @DecimalMin(value = "-180.0", message = "Longitude do ponto de encontro inválida")
    @DecimalMax(value = "180.0", message = "Longitude do ponto de encontro inválida")
    private BigDecimal longitude;

    @Valid
    private EnderecoRequest endereco;
}