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
                @Index(name = "idx_conexao_usuaria_a", columnList = "usuaria_a_id"),
                @Index(name = "idx_conexao_usuaria_b", columnList = "usuaria_b_id"),
                @Index(name = "idx_conexao_status",    columnList = "status")
        }
)
public class Conexao {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne
    @JoinColumn(name = "usuaria_a_id", nullable = false)
    private Usuaria usuariaA;

    @ManyToOne
    @JoinColumn(name = "usuaria_b_id", nullable = false)
    private Usuaria usuariaB;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusConexao status;

    private OffsetDateTime criadaEm;
    private OffsetDateTime removidaEm;

    @PrePersist
    protected void onCreate() {
        this.criadaEm = OffsetDateTime.now(ZoneId.of("America/Sao_Paulo"));
        if (this.status == null) {
            this.status = StatusConexao.ATIVA;
        }
    }
}