package br.com.together.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.time.*;

@Getter
@Setter
@Entity
public class TokenConfirmacao {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    private String token;

    @Enumerated(EnumType.STRING)
    @NotNull
    private TipoToken tipo;

    private LocalDateTime criadoEm;

    private LocalDateTime expiracao;

    @ManyToOne
    private Usuaria usuaria;
}