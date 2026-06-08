package br.com.together.request;

import br.com.together.model.TipoVisibilidadeEnum;
import br.com.together.model.VisibilidadePerfilEnum;
import jakarta.validation.constraints.NotNull;

/**
 * REQUEST: Atualizar Configurações de Visibilidade
 * 
 * Enviado pelo frontend para atualizar as preferências de privacidade.
 * Todas as propriedades têm validação para garantir integridade dos dados.
 */
public record AtualizarConfiguracaoVisibilidadeRequest(
        @NotNull(message = "A visibilidade do perfil é obrigatória")
        VisibilidadePerfilEnum visibilidadePerfil,

        @NotNull(message = "A visibilidade da bio é obrigatória")
        TipoVisibilidadeEnum bio,

        @NotNull(message = "A visibilidade da foto é obrigatória")
        TipoVisibilidadeEnum foto,

        @NotNull(message = "A visibilidade do telefone é obrigatória")
        TipoVisibilidadeEnum telefone,

        @NotNull(message = "A visibilidade da idade é obrigatória")
        TipoVisibilidadeEnum idade,

        @NotNull(message = "Exibir avaliação é obrigatório")
        Boolean exibirAvaliacao,

        @NotNull(message = "Exibir conexões comuns é obrigatório")
        Boolean exibirConexoesComuns,

        @NotNull(message = "Exibir trajetos compartilhados é obrigatório")
        Boolean exibirTrajetosCompartilhados,

        @NotNull(message = "Compartilhar localização imprecisa é obrigatório")
        Boolean compartilharLocalizacaoImprecisa
) {
}
