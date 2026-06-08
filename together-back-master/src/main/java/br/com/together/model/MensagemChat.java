package br.com.together.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.Map;

@Getter
@Setter
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(
        name = "mensagem_chat",
        indexes = {
                @Index(name = "idx_mensagem_rota_data", columnList = "rota_id, data_envio"),
                @Index(name = "idx_mensagem_remetente", columnList = "remetente_id"),
                @Index(name = "idx_mensagem_tipo", columnList = "tipo")
        }
)
public class MensagemChat {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(columnDefinition = "TEXT")
    private String conteudo;

    @Enumerated(EnumType.STRING)
    @NotNull
    private TipoMensagem tipo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rota_id", nullable = false)
    @NotNull
    private Rota rota;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "remetente_id")
    private Usuaria remetente; //null quando tipo == SISTEMA

    private OffsetDateTime dataEnvio;

    /**
     * Armazena metadados de mensagens de sistema, como o tipo de evento que a gerou.
     * Exemplo: {"evento": "PARTICIPANTE_ENTROU", "nomeParticipante": "Ana"}
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private Map<String, String> metadata;

    @PrePersist
    protected void onCreate() {
        this.dataEnvio = OffsetDateTime.now(ZoneId.of("America/Sao_Paulo"));
    }
}