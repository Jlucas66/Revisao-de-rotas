package br.com.together.model;

/**
 * ENUM: Visibilidade do Perfil
 * 
 * Define os níveis de visibilidade do perfil da usuária para outras usuárias.
 * 
 * Valores:
 * - PUBLICA: Perfil visível para todas as usuárias da plataforma
 * - RESTRITA: Perfil visível apenas para amigas e contatos conectados
 * - PRIVADA: Perfil visível apenas para a própria usuária (configurações pessoais)
 */
public enum VisibilidadePerfilEnum {
    PUBLICA,    // Visível para todas
    RESTRITA,   // Visível para amigas/contatos
    PRIVADA     // Visível apenas para si mesma
}
