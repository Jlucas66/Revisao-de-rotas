package br.com.together.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.time.ZoneId;

@Getter
@Setter
@Entity
@Table(name = "interacao_relato", uniqueConstraints = {
        // Impede que a mesma usuária vote duas vezes no mesmo relato
        @UniqueConstraint(columnNames = {"relato_id", "usuaria_id"})
})
public class InteracaoRelato {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "relato_id")
    private Relato relato;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuaria_id")
    private Usuaria usuaria;

    @Enumerated(EnumType.STRING)
    @NotNull
    private TipoInteracaoEnum tipoInteracao;

    @Column(columnDefinition = "TEXT")
    private String motivo;  // Opcional: contexto da denúncia

    @NotNull
    private OffsetDateTime dataInteracao;

    @PrePersist
    protected void onCreate() {
        this.dataInteracao = OffsetDateTime.now(ZoneId.of("America/Sao_Paulo"));
    }
}