package br.com.together.request;

import br.com.together.model.VisibilidadeRota;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Getter
@Setter
public class CriarRotaRequest {

    @NotBlank(message = "O nome da rota é obrigatório")
    @Size(min = 3, max = 100, message = "O nome da rota deve possuir entre 3 e 100 caracteres")
    private String nome;

    @NotNull(message = "A latitude de origem é obrigatória")
    @DecimalMin(value = "-90.0", message = "Latitude de origem inválida")
    @DecimalMax(value = "90.0", message = "Latitude de origem inválida")
    private BigDecimal origemLatitude;

    @NotNull(message = "A longitude de origem é obrigatória")
    @DecimalMin(value = "-180.0", message = "Longitude de origem inválida")
    @DecimalMax(value = "180.0", message = "Longitude de origem inválida")
    private BigDecimal origemLongitude;

    @NotNull(message = "A latitude de destino é obrigatória")
    @DecimalMin(value = "-90.0", message = "Latitude de destino inválida")
    @DecimalMax(value = "90.0", message = "Latitude de destino inválida")
    private BigDecimal destinoLatitude;

    @NotNull(message = "A longitude de destino é obrigatória")
    @DecimalMin(value = "-180.0", message = "Longitude de destino inválida")
    @DecimalMax(value = "180.0", message = "Longitude de destino inválida")
    private BigDecimal destinoLongitude;

    @NotBlank(message = "O nome da origem é obrigatório")
    private String nomeOrigem;

    @NotBlank(message = "O nome do destino é obrigatório")
    private String nomeDestino;

    @NotNull(message = "O horário de partida é obrigatório")
    private OffsetDateTime horarioPartida;

    @NotNull(message = "A visibilidade é obrigatória")
    private VisibilidadeRota visibilidade;

    @Valid
    @NotNull(message = "O ponto de encontro é obrigatório")
    private PontoEncontroRequest pontoEncontro;
}