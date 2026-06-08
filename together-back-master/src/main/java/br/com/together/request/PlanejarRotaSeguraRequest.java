package br.com.together.request;

import br.com.together.model.PreferenciaRota;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PlanejarRotaSeguraRequest {

    @NotNull(message = "A origem é obrigatória")
    private LocalizacaoRequest origem;

    @NotNull(message = "O destino é obrigatório")
    private LocalizacaoRequest destino;

    @NotNull(message = "A preferência é obrigatória")
    private PreferenciaRota preferencia;
}