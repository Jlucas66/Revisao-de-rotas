package br.com.together.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;

@Getter
@Setter
@Entity
@NoArgsConstructor
@AllArgsConstructor
public class Rota {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @NotBlank(message = "O nome da rota é obrigatório")
    private String nome;

    @NotNull(message = "A latitude origem é obrigatória")
    @DecimalMin(value = "-90.0", message = "Latitude inválida")
    @DecimalMax(value = "90.0", message = "Latitude inválida")
    @Column(precision = 10, scale = 7)
    private BigDecimal origemLatitude;

    @NotNull(message = "A longitude origem é obrigatória")
    @DecimalMin(value = "-180.0", message = "Longitude inválida")
    @DecimalMax(value = "180.0", message = "Longitude inválida")
    @Column(precision = 10, scale = 7)
    private BigDecimal origemLongitude;

    @NotNull(message = "A latitude destino é obrigatória")
    @DecimalMin(value = "-90.0", message = "Latitude inválida")
    @DecimalMax(value = "90.0", message = "Latitude inválida")
    @Column(precision = 10, scale = 7)
    private BigDecimal destinoLatitude;

    @NotNull(message = "A longitude destino é obrigatória")
    @DecimalMin(value = "-180.0", message = "Longitude inválida")
    @DecimalMax(value = "180.0", message = "Longitude inválida")
    @Column(precision = 10, scale = 7)
    private BigDecimal destinoLongitude;

    @NotBlank(message = "O nome da origem é obrigatório")
    private String nomeOrigem;

    @NotBlank(message = "O nome do destino é obrigatório")
    private String nomeDestino;

    @NotNull
    private OffsetDateTime horarioPartida;

    private OffsetDateTime horarioChegada;

    private Integer tempoEstimado;

    private Double distanciaEstimada;

    @Enumerated(EnumType.STRING)
    @NotNull
    private VisibilidadeRota visibilidade;

    @Enumerated(EnumType.STRING)
    @NotNull
    private StatusRota status;

    @ManyToOne
    @JoinColumn(name = "usuaria_id")
    private Usuaria usuaria;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "ponto_encontro_id")
    private PontoEncontro pontoEncontro;

    @OneToMany(mappedBy = "rota", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ParticipacaoRota> participacoes;

    @OneToMany(mappedBy = "rota", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ConviteRota> convites;

    private OffsetDateTime criadoEm;
    private OffsetDateTime canceladaEm;
    private String canceladaPorId;

    @OneToMany(mappedBy = "rota", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MensagemChat> mensagens;

    @PrePersist
    protected void onCreate() {
        this.criadoEm = OffsetDateTime.now(ZoneId.of("America/Sao_Paulo"));
    }

    @Column(columnDefinition = "integer default 4")
    private Integer limiteParticipantes = 4;
}