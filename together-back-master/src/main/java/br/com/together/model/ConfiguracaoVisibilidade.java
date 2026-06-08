package br.com.together.model;

import jakarta.persistence.*;
import lombok.*;
import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

/**
 * ENTIDADE: ConfiguracaoVisibilidade
 * 
 * Armazena as preferências de visibilidade/privacidade de uma usuária.
 * 
 * Estrutura:
 * 1. VISIBILIDADE DO PERFIL (visibilidadePerfil)
 *    - PUBLICA: Perfil visível para todas
 *    - RESTRITA: Apenas amigas/contatos
 *    - PRIVADA: Apenas para si mesma
 * 
 * 2. VISIBILIDADE DE CAMPOS (bio, foto, telefone, idade)
 *    - TODAS: Público
 *    - AMIGAS: Apenas amigas/contatos
 *    - NINGUEM: Oculto
 * 
 * 3. VISIBILIDADE DE INFORMAÇÕES (booleanos)
 *    - exibirAvaliacao: Mostrar estrelas e avaliações
 *    - exibirConexoesComuns: Mostrar amigas em comum
 *    - exibirTrajetosCompartilhados: Mostrar rotas compartilhadas
 * 
 * 4. COMPARTILHAMENTO DE LOCALIZAÇÃO
 *    - compartilharLocalizacaoImprecisa: Compartilhar localização aproximada no mapa
 *      (nunca retorna coordenadas exatas, apenas região/raio)
 */
@Getter
@Setter
@Entity
@Table(name = "configuracao_visibilidade")
@AllArgsConstructor
@NoArgsConstructor
public class ConfiguracaoVisibilidade {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    // ===== RELACIONAMENTO COM USUÁRIA =====
    
    @OneToOne
    @JoinColumn(name = "usuaria_id", nullable = false, unique = true)
    private Usuaria usuaria;

    // ===== VISIBILIDADE DO PERFIL =====
    
    @Enumerated(EnumType.STRING)
    @NotNull(message = "A visibilidade do perfil é obrigatória")
    private VisibilidadePerfilEnum visibilidadePerfil;

    // ===== VISIBILIDADE DE CAMPOS DE INFORMAÇÃO =====
    
    /**
     * Bio/Biografia da usuária
     * - TODAS: Visível para todas as usuárias
     * - AMIGAS: Visível apenas para contatos conectados
     * - NINGUEM: Oculta a bio para todos (exceto si mesma)
     */
    @Enumerated(EnumType.STRING)
    @NotNull(message = "A visibilidade da bio é obrigatória")
    private TipoVisibilidadeEnum bio;

    /**
     * Foto de perfil
     * - TODAS: Visível para todas as usuárias
     * - AMIGAS: Visível apenas para contatos conectados
     * - NINGUEM: Oculta a foto (usa foto padrão)
     */
    @Enumerated(EnumType.STRING)
    @NotNull(message = "A visibilidade da foto é obrigatória")
    private TipoVisibilidadeEnum foto;

    /**
     * Número de telefone
     * - TODAS: Visível para todas (não recomendado)
     * - AMIGAS: Visível apenas para amigas
     * - NINGUEM: Oculto (padrão recomendado)
     */
    @Enumerated(EnumType.STRING)
    @NotNull(message = "A visibilidade do telefone é obrigatória")
    private TipoVisibilidadeEnum telefone;

    /**
     * Idade/Data de nascimento
     * - TODAS: Visível para todas
     * - AMIGAS: Visível apenas para amigas
     * - NINGUEM: Oculto
     */
    @Enumerated(EnumType.STRING)
    @NotNull(message = "A visibilidade da idade é obrigatória")
    private TipoVisibilidadeEnum idade;

    // ===== VISIBILIDADE DE INFORMAÇÕES ADICIONAIS =====
    
    /**
     * Exibir avaliação (estrelas e comentários de avaliações)
     * Só funciona se visibilidadePerfil != PRIVADA
     */
    @NotNull(message = "Exibir avaliação é obrigatório")
    private Boolean exibirAvaliacao;

    /**
     * Exibir conexões comuns (amigas em comum)
     * Só funciona se visibilidadePerfil != PRIVADA
     */
    @NotNull(message = "Exibir conexões comuns é obrigatório")
    private Boolean exibirConexoesComuns;

    /**
     * Exibir trajetos compartilhados (rotas que compartilhou)
     * Depende das configurações de visibilidade de rotas (VisibilidadeRota)
     */
    @NotNull(message = "Exibir trajetos compartilhados é obrigatório")
    private Boolean exibirTrajetosCompartilhados;

    // ===== COMPARTILHAMENTO DE LOCALIZAÇÃO =====
    
    /**
     * Compartilhar localização IMPRECISA no mapa
     * 
     * Quando ativado:
     * - Usuária aparece no mapa com localização aproximada
     * - Nunca expõe coordenadas exatas (lat/lng precisos)
     * - Retorna dados agregados: raio, região, área aproximada
     * - Aumenta segurança sem expor posição exata
     * 
     * Quando desativado:
     * - Usuária não aparece no mapa live
     * - Ainda pode compartilhar rotas (controle separado)
     */
    @NotNull(message = "Compartilhar localização imprecisa é obrigatório")
    private Boolean compartilharLocalizacaoImprecisa;

    // ===== AUDITORIA =====
    
    @NotNull
    private LocalDateTime dataCriacao;

    @NotNull
    private LocalDateTime dataUltimaAtualizacao;

    /**
     * CONSTRUTOR: Configuração Padrão
     * 
     * Cria uma configuração com valores padrão (conservadores para privacidade):
     * - Perfil: RESTRITA (apenas amigas podem ver)
     * - Bio, Foto, Idade: AMIGAS (apenas amigas veem)
     * - Telefone: NINGUEM (nunca exibir)
     * - Avaliação: true (mostrar)
     * - Conexões comuns: true (mostrar)
     * - Trajetos compartilhados: false (não mostrar por padrão)
     * - Localização imprecisa: true (compartilhar com segurança)
     */
    public ConfiguracaoVisibilidade(Usuaria usuaria) {
        this.usuaria = usuaria;
        this.visibilidadePerfil = VisibilidadePerfilEnum.RESTRITA;
        this.bio = TipoVisibilidadeEnum.AMIGAS;
        this.foto = TipoVisibilidadeEnum.AMIGAS;
        this.telefone = TipoVisibilidadeEnum.NINGUEM;
        this.idade = TipoVisibilidadeEnum.AMIGAS;
        this.exibirAvaliacao = true;
        this.exibirConexoesComuns = true;
        this.exibirTrajetosCompartilhados = false;
        this.compartilharLocalizacaoImprecisa = true;
        LocalDateTime agora = LocalDateTime.now();
        this.dataCriacao = agora;
        this.dataUltimaAtualizacao = agora;
    }
}
