package br.com.together.request;

import br.com.together.model.TipoRelatoEnum;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Getter
@Setter
public class CriarRelatoRequest {

    @NotNull(message = "Selecione um tipo de ocorrência")
    private TipoRelatoEnum tipo;

    @Size(min = 100, max = 500, message = "A descrição deve possuir entre 100 e 500 caracteres")
    private String descricao;

    @NotNull(message = "A latitude é obrigatória")
    @DecimalMin(value = "-90.0", message = "Latitude inválida")
    @DecimalMax(value = "90.0", message = "Latitude inválida")
    private BigDecimal latitude;

    @NotNull(message = "A longitude é obrigatória")
    @DecimalMin(value = "-180.0", message = "Longitude inválida")
    @DecimalMax(value = "180.0", message = "Longitude inválida")
    private BigDecimal longitude;

    @NotNull(message = "O horário da ocorrência é obrigatório")
    private OffsetDateTime horarioOcorrido;
}