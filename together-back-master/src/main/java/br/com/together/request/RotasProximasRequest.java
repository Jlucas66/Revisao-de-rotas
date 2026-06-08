package br.com.together.request;

import br.com.together.model.FiltroHorarioRota;
import br.com.together.model.OrdenacaoRota;
import br.com.together.model.VisibilidadeRota;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Getter
@Setter
public class RotasProximasRequest {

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
    @Max(value = 50000, message = "O raio máximo permitido é 50.000 metros")
    private BigDecimal raio;

    private String busca;

    private OrdenacaoRota ordenacao;

    @Positive(message = "A distância máxima deve ser positiva")
    private Double distanciaMaxima;

    private FiltroHorarioRota horario;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private OffsetDateTime horarioInicio;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private OffsetDateTime horarioFim;

    private VisibilidadeRota visibilidade;

    private int page = 0;
    private int size = 20;
}