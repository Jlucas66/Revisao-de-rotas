package br.com.together.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Getter
@Setter
@Entity
@NoArgsConstructor
@AllArgsConstructor
public class PontoEncontro {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    private Boolean igualAoInicioDaRota;

    @NotBlank(message = "O nome do local é obrigatório")
    private String nomeLocal;

    @NotNull(message = "A latitude do ponto de encontro é obrigatória")
    @DecimalMin(value = "-90.0", message = "Latitude inválida")
    @DecimalMax(value = "90.0", message = "Latitude inválida")
    @Column(precision = 10, scale = 7)
    private BigDecimal latitude;

    @NotNull(message = "A longitude do ponto de encontro é obrigatória")
    @DecimalMin(value = "-180.0", message = "Longitude inválida")
    @DecimalMax(value = "180.0", message = "Longitude inválida")
    @Column(precision = 10, scale = 7)
    private BigDecimal longitude;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "endereco_id")
    private Endereco endereco;

    @CreationTimestamp
    private OffsetDateTime criadoEm;

    @UpdateTimestamp
    private OffsetDateTime atualizadoEm;
}