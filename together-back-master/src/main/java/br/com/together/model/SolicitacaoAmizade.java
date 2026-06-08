package br.com.together.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.OffsetDateTime;
import java.time.ZoneId;

@Getter
@Setter
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(
        indexes = {
                @Index(name = "idx_solicitacao_solicitante",  columnList = "solicitante_id"),
                @Index(name = "idx_solicitacao_destinataria", columnList = "destinataria_id"),
                @Index(name = "idx_solicitacao_status",       columnList = "status")
        }
)
public class SolicitacaoAmizade {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne
    @JoinColumn(name = "solicitante_id", nullable = false)
    private Usuaria solicitante;

    @ManyToOne
    @JoinColumn(name = "destinataria_id", nullable = false)
    private Usuaria destinataria;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusSolicitacao status;

    private OffsetDateTime criadaEm;
    private OffsetDateTime respondidaEm;

    @PrePersist
    protected void onCreate() {
        this.criadaEm = OffsetDateTime.now(ZoneId.of("America/Sao_Paulo"));
        if (this.status == null) {
            this.status = StatusSolicitacao.PENDENTE;
        }
    }
}