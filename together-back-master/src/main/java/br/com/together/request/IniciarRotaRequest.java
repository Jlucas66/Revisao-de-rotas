package br.com.together.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class IniciarRotaRequest {
    @NotBlank(message = "O ID da rota planejada é obrigatório")
    private String rotaPlanejadaId;
}