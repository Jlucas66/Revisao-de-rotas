package br.com.together.model;

import jakarta.persistence.*;
import lombok.*;
import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.br.CPF;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.*;

import java.time.*;
import java.util.Collection;
import java.util.List;

@Getter
@Setter
@Entity
@Table(indexes = {
    @Index(name = "idx_email", columnList = "email"),
    @Index(name = "idx_cpf", columnList = "cpf")
})
@AllArgsConstructor
@NoArgsConstructor
public class Usuaria implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @NotBlank(message = "O nome é obrigatório")
    private String nome;

    @Column(unique = true)
    @CPF(message = "CPF inválido")
    private String cpf;

    @Column(unique = true)
    @NotBlank(message = "O email é obrigatório")
    @Email(message = "Email inválido")
    private String email;

    @NotBlank(message = "A senha é obrigatória")
    private String senhaHash;

    @Column(unique = true)
    @NotBlank(message = "O telefone é obrigatório")
    private String telefone;

    @Column(columnDefinition = "TEXT")
    private String bio;

    @Column(columnDefinition = "TEXT")
    private String fotoPerfil;

    private Boolean isMulher;

    @NotNull(message = "A data de nascimento é obrigatória")
    private LocalDate dataNascimento;

    @NotNull
    private LocalDateTime dataCadastro;

    @NotNull
    private LocalDateTime modificacaoConta;

    private Double estrelas;
    private Integer quantidadeAvaliacoes;
    private Integer quantidadeViagens;

    @Enumerated(EnumType.STRING)
    @NotNull
    private StatusConta statusConta;

    @OneToMany(mappedBy = "usuaria")
    private List<Relato> relatos; //relacionamento bidirecional, aqui não cria coluna

    @OneToOne(mappedBy = "usuaria", cascade = CascadeType.ALL, orphanRemoval = true)
    private ConfiguracaoNotificacao configuracaoNotificacao;

    @OneToOne(mappedBy = "usuaria", cascade = CascadeType.ALL, orphanRemoval = true)
    private ConfiguracaoVisibilidade configuracaoVisibilidade;

    public Usuaria(String nome, String cpf, String email, String senhaHash, String telefone, String bio, String fotoPerfil, Boolean isMulher, LocalDate dataNascimento) {
        this.nome = nome;
        this.cpf = cpf;
        this.email = email;
        this.senhaHash = senhaHash;
        this.bio = bio;
        this.telefone = telefone;
        this.fotoPerfil = fotoPerfil;
        this.isMulher = isMulher;
        this.dataNascimento = dataNascimento;
        this.estrelas = null;
        this.quantidadeAvaliacoes = 0;
        this.quantidadeViagens = 0;
        this.statusConta = StatusConta.AGUARDANDO;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of();
    }

    @Override
    public @Nullable String getPassword() {
        return this.senhaHash;
    }

    @Override
    public String getUsername() {
        return this.id;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return this.statusConta == StatusConta.ATIVA;
    }

    @PrePersist
    protected void onCreate() {
        ZoneId fusoBrasilia = ZoneId.of("America/Sao_Paulo");
        this.dataCadastro = LocalDateTime.now(fusoBrasilia);
        this.modificacaoConta = LocalDateTime.now(fusoBrasilia);
    }

    @PreUpdate
    protected void onUpdate() {
        ZoneId fusoBrasilia = ZoneId.of("America/Sao_Paulo");
        this.modificacaoConta = LocalDateTime.now(fusoBrasilia);
    }
}