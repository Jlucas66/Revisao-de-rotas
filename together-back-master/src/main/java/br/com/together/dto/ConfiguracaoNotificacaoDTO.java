package br.com.together.dto;

import br.com.together.model.ConfiguracaoNotificacao;
import br.com.together.model.TipoAlertaEnum;
import br.com.together.model.TipoRelatoEnum;

import java.util.List;

public record ConfiguracaoNotificacaoDTO(
        String id,
        TipoAlertaEnum tipoAlerta,
        List<TipoRelatoEnum> tiposPersonalizados,
        Integer raioAlcanceMetros,
        Boolean silenciarGrupos,
        Boolean silenciarContatos
) {
    public ConfiguracaoNotificacaoDTO(ConfiguracaoNotificacao configuracao) {
        this(
                configuracao.getId(),
                configuracao.getTipoAlerta(),
                configuracao.getTiposPersonalizados(),
                configuracao.getRaioAlcanceMetros(),
                configuracao.getSilenciarGrupos(),
                configuracao.getSilenciarContatos()
        );
    }
}
