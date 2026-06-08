package br.com.together.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.OffsetDateTime;
import java.time.ZoneId;

@Getter
@Setter
@Entity
@NoArgsConstructor
@AllArgsConstructor
public class ConviteRota {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne
    @JoinColumn(name = "rota_id", nullable = false)
    @NotNull
    private Rota rota;

    @ManyToOne
    @JoinColumn(name = "convidada_id", nullable = false)
    @NotNull
    private Usuaria convidada;

    @ManyToOne
    @JoinColumn(name = "convidada_por_id", nullable = false)
    @NotNull
    private Usuaria convidadaPor;

    @Enumerated(EnumType.STRING)
    @NotNull
    private StatusConvite status = StatusConvite.PENDENTE;

    private OffsetDateTime criadoEm;

    private java.time.OffsetDateTime expiraEm;
    
    private java.time.OffsetDateTime respondidoEm;

    @PrePersist
    protected void onCreate() {
        this.criadoEm = OffsetDateTime.now(ZoneId.of("America/Sao_Paulo"));
    }
}