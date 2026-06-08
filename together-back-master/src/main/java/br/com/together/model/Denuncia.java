package br.com.together.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.OffsetDateTime;
import java.time.ZoneId;

@Getter
@Setter
@Entity
@NoArgsConstructor
@AllArgsConstructor
public class Denuncia {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Enumerated(EnumType.STRING)
    @NotNull
    private TipoAlvoDenuncia tipoAlvo;

    @NotNull
    private String alvoId;

    @NotBlank(message = "O motivo da denúncia é obrigatório")
    @Column(columnDefinition = "TEXT")
    private String motivo;

    @Enumerated(EnumType.STRING)
    @NotNull
    private StatusDenuncia status;

    @ManyToOne
    @JoinColumn(name = "denunciante_id", nullable = false)
    @NotNull
    private Usuaria denunciante;

    private OffsetDateTime dataEnvio;

    @PrePersist
    protected void onCreate() {
        this.dataEnvio = OffsetDateTime.now(ZoneId.of("America/Sao_Paulo"));
        this.status = StatusDenuncia.PENDENTE;
    }
}