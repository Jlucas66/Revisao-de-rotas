package br.com.together.model;

/**
 * ENUM: Tipo de Visibilidade de Informações
 * 
 * Define quem pode visualizar informações específicas do perfil (bio, foto, telefone, idade).
 * Este enum controla a granularidade das configurações de privacidade.
 * 
 * Valores:
 * - TODAS: Informação visível para todas as usuárias da plataforma
 * - AMIGAS: Informação visível apenas para contatos/amigas conectadas
 * - NINGUEM: Informação ocultada para todas as outras usuárias
 */
public enum TipoVisibilidadeEnum {
    TODAS,      // Visível para todas as usuárias
    AMIGAS,     // Visível apenas para amigas/contatos conectados
    NINGUEM     // Não visível para ninguém (exceto para si mesma)
}
