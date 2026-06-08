package br.com.together.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneId;

@Getter
@Setter
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(
        name = "rota_planejada",
        indexes = {
                @Index(name = "idx_rota_planejada_usuaria_status", columnList = "usuaria_id, status")
        }
)
public class RotaPlanejada {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne
    @JoinColumn(name = "usuaria_id", nullable = false)
    private Usuaria usuaria;

    @Column(precision = 10, scale = 7)
    private BigDecimal origemLatitude;
    @Column(precision = 10, scale = 7)
    private BigDecimal origemLongitude;
    private String nomeOrigem;

    @Column(precision = 10, scale = 7)
    private BigDecimal destinoLatitude;
    @Column(precision = 10, scale = 7)
    private BigDecimal destinoLongitude;
    private String nomeDestino;

    private String nome;
    private Integer pontuacaoSeguranca;

    @Enumerated(EnumType.STRING)
    private PreferenciaRota preferencia;

    private Integer tempoEstimado;
    private Double distanciaEstimada;

    @Column(columnDefinition = "TEXT")
    private String polyline;

    @Column(columnDefinition = "TEXT")
    private String alertasJson;

    @Column(columnDefinition = "TEXT")
    private String recomendacoesJson;

    private OffsetDateTime criadaEm;
    private OffsetDateTime expiraEm;

    @Enumerated(EnumType.STRING)
    private StatusRotaPlanejada status;

    @Enumerated(EnumType.STRING)
    private NivelSeguranca nivelSeguranca;

    @PrePersist
    protected void onCreate() {
        this.criadaEm = OffsetDateTime.now(ZoneId.of("America/Sao_Paulo"));
        this.expiraEm = this.criadaEm.plusHours(8);
        this.status = StatusRotaPlanejada.PENDENTE;
    }
}