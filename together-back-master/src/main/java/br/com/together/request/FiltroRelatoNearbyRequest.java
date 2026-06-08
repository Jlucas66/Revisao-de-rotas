package br.com.together.request;

import br.com.together.model.OrdenacaoRelatoEnum;
import br.com.together.model.TipoRelatoEnum;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Getter
@Setter
public class FiltroRelatoNearbyRequest {

    @NotNull(message = "A latitude é obrigatória")
    @DecimalMin(value = "-90.0", message = "Latitude inválida")
    @DecimalMax(value = "90.0", message = "Latitude inválida")
    private BigDecimal latitude;

    @NotNull(message = "A longitude é obrigatória")
    @DecimalMin(value = "-180.0", message = "Longitude inválida")
    @DecimalMax(value = "180.0", message = "Longitude inválida")
    private BigDecimal longitude;

    @NotNull(message = "O raio é obrigatório")
    @Positive(message = "O raio deve ser positivo")
    private Double raioMetros;

    private TipoRelatoEnum tipo;

    private OffsetDateTime periodo;

    private OrdenacaoRelatoEnum ordenacao = OrdenacaoRelatoEnum.DATE;
}