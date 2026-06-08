package br.com.together.dto;

import br.com.together.model.ConfiguracaoVisibilidade;
import br.com.together.model.TipoVisibilidadeEnum;
import br.com.together.model.VisibilidadePerfilEnum;

/**
 * DTO: Configuração de Visibilidade (Response)
 * 
 * Enviado ao frontend quando a usuária busca suas configurações.
 * Contém todos os dados de privacidade/visibilidade da usuária.
 */
public record ConfiguracaoVisibilidadeDTO(
        String id,
        VisibilidadePerfilEnum visibilidadePerfil,
        TipoVisibilidadeEnum bio,
        TipoVisibilidadeEnum foto,
        TipoVisibilidadeEnum telefone,
        TipoVisibilidadeEnum idade,
        Boolean exibirAvaliacao,
        Boolean exibirConexoesComuns,
        Boolean exibirTrajetosCompartilhados,
        Boolean compartilharLocalizacaoImprecisa
) {
    /**
     * CONSTRUTOR: Do Entity para DTO
     * 
     * Converte a entidade JPA em DTO para ser serializada em JSON.
     */
    public ConfiguracaoVisibilidadeDTO(ConfiguracaoVisibilidade configuracao) {
        this(
                configuracao.getId(),
                configuracao.getVisibilidadePerfil(),
                configuracao.getBio(),
                configuracao.getFoto(),
                configuracao.getTelefone(),
                configuracao.getIdade(),
                configuracao.getExibirAvaliacao(),
                configuracao.getExibirConexoesComuns(),
                configuracao.getExibirTrajetosCompartilhados(),
                configuracao.getCompartilharLocalizacaoImprecisa()
        );
    }
}
