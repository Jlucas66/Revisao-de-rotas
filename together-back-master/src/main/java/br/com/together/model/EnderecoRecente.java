package br.com.together.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Getter
@Setter
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(indexes = {
        @Index(name = "idx_endereco_recente_usuaria_id", columnList = "usuaria_id"),
        @Index(name = "idx_endereco_recente_ultimo_uso", columnList = "ultimoUsoEm")
})
public class EnderecoRecente {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @NotBlank(message = "O nome do local é obrigatório")
    private String nome;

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

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuaria_id", nullable = false)
    private Usuaria usuaria;

    @CreationTimestamp
    private OffsetDateTime criadoEm;

    @NotNull
    private OffsetDateTime ultimoUsoEm;

    @PrePersist
    @PreUpdate
    protected void atualizarUltimoUso() {
        this.ultimoUsoEm = OffsetDateTime.now();
    }
}