package br.com.together.model;

import jakarta.persistence.*;
import lombok.*;
import jakarta.validation.constraints.*;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "configuracao_notificacao")
@AllArgsConstructor
@NoArgsConstructor
public class ConfiguracaoNotificacao {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @OneToOne
    @JoinColumn(name = "usuaria_id", nullable = false, unique = true)
    private Usuaria usuaria;

    @Enumerated(EnumType.STRING)
    @NotNull(message = "O tipo de alerta é obrigatório")
    private TipoAlertaEnum tipoAlerta;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "configuracao_notificacao_tipos_personalizados", 
                     joinColumns = @JoinColumn(name = "configuracao_id"))
    @Column(name = "tipo_relato")
    @Enumerated(EnumType.STRING)
    private List<TipoRelatoEnum> tiposPersonalizados;

    @Min(value = 100, message = "Raio mínimo é 100 metros")
    @Max(value = 50000, message = "Raio máximo é 50000 metros")
    @NotNull(message = "O raio de alcance é obrigatório")
    private Integer raioAlcanceMetros;

    @NotNull(message = "Silenciar grupos é obrigatório")
    private Boolean silenciarGrupos;

    @NotNull(message = "Silenciar contatos é obrigatório")
    private Boolean silenciarContatos;

    @NotNull
    private LocalDateTime dataCriacao;

    @NotNull
    private LocalDateTime dataUltimaAtualizacao;

    public ConfiguracaoNotificacao(Usuaria usuaria) {
        this.usuaria = usuaria;
        this.tipoAlerta = TipoAlertaEnum.TODOS;
        this.raioAlcanceMetros = 5000;
        this.silenciarGrupos = false;
        this.silenciarContatos = false;
        LocalDateTime agora = LocalDateTime.now();
        this.dataCriacao = agora;
        this.dataUltimaAtualizacao = agora;
    }
}
