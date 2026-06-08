package br.com.together.request;

import br.com.together.model.TipoAlertaEnum;
import br.com.together.model.TipoRelatoEnum;
import jakarta.validation.constraints.*;

import java.util.List;

public record AtualizarConfiguracaoNotificacaoRequest(
        @NotNull(message = "O tipo de alerta é obrigatório")
        TipoAlertaEnum tipoAlerta,

        List<TipoRelatoEnum> tiposPersonalizados,

        @NotNull(message = "O raio de alcance é obrigatório")
        @Min(value = 100, message = "Raio mínimo é 100 metros")
        @Max(value = 50000, message = "Raio máximo é 50000 metros")
        Integer raioAlcanceMetros,

        @NotNull(message = "Silenciar grupos é obrigatório")
        Boolean silenciarGrupos,

        @NotNull(message = "Silenciar contatos é obrigatório")
        Boolean silenciarContatos
) {
}
