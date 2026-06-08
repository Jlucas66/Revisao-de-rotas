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
@Table(
    name = "participacao_rota",
    uniqueConstraints = {
        @UniqueConstraint(
            columnNames = {"rota_id", "usuaria_id"}
        )
    },
    indexes = {
        @Index(
            name = "idx_rota_status",
            columnList = "rota_id,status"
        ),
        @Index(
            name = "idx_usuaria_id",
            columnList = "usuaria_id"
        )
    }
) //CRIA O INDEX DE "ROTA_ID" E "USUARIA_ID" PARA EVITAR QUE TENHA MAIS DE UMA PARTICIPAÇÃO PARA A MESMA USUÁRIA NA MESMA ROTA
public class ParticipacaoRota {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne
    @JoinColumn(name = "rota_id", nullable = false)
    @NotNull
    private Rota rota;

    @ManyToOne
    @JoinColumn(name = "usuaria_id", nullable = false)
    @NotNull
    private Usuaria usuaria;

    private Boolean ehAdmin = false;

    @Enumerated(EnumType.STRING)
    @NotNull
    private StatusParticipacao status;

    private OffsetDateTime dataEntrada;

    private OffsetDateTime dataSaida;

    private Boolean notificacoesAtivas = true;

    private Boolean confirmouPontoEncontro = false;
    
    private java.time.OffsetDateTime confirmouPontoEncontroEm;

    @PrePersist
    protected void onCreate() {
        this.dataEntrada = OffsetDateTime.now(ZoneId.of("America/Sao_Paulo"));
    }
}