package br.com.together.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DenunciarRotaRequest {

    @NotBlank(message = "Informe o motivo da denúncia")
    @Size(max = 500, message = "O motivo deve ter no máximo 500 caracteres")
    private String motivo;
}