package br.com.together.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;
import java.time.*;

@Getter
@Setter
@Entity
@Table(name = "relato", indexes = {
        @Index(name = "idx_relato_lat_lon", columnList = "latitude, longitude"),
        @Index(name = "idx_relato_horario_ocorrido", columnList = "horario_ocorrido")
})
@AllArgsConstructor
@NoArgsConstructor
public class Relato {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(columnDefinition = "TEXT")
    private String descricao;

    @NotNull(message = "A latitude é obrigatória")
    @DecimalMin(value = "-90.0", message = "Latitude inválida")
    @DecimalMax(value = "90.0", message = "Latitude inválida")
    @Column(precision = 10, scale = 7)
    private BigDecimal latitude;

    @NotNull(message = "A longitude é obrigatória")
    @DecimalMin(value = "-180.0", message = "Longitude inválida")
    @DecimalMax(value = "180.0", message = "Longitude inválida")
    @Column(precision = 10, scale = 7)
    private BigDecimal longitude;

    @NotNull(message = "O horário da ocorrência é obrigatório")
    private OffsetDateTime horarioOcorrido;

    @NotNull
    private OffsetDateTime horarioEnvio;

    @Enumerated(EnumType.STRING)
    @NotNull
    private TipoRelatoEnum tipo;

    @Enumerated(EnumType.STRING)
    @NotNull
    private NivelRiscoEnum nivelRisco;

    @NotNull
    @ManyToOne
    @JoinColumn(name = "usuaria_id")
    private Usuaria usuaria;

    @NotNull
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "endereco_id")
    private Endereco endereco;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private StatusRelatoEnum status = StatusRelatoEnum.ATIVO;

    @PrePersist
    protected void onCreate() {
        this.horarioEnvio = OffsetDateTime.now(ZoneId.of("America/Sao_Paulo"));
        if (this.status == null) {
            this.status = StatusRelatoEnum.ATIVO;
        }
    }
}