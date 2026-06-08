package br.com.together.request;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AlterarSenhaRequest {

    private String senhaAtual;
    private String novaSenha;
    private String confirmacaoSenha;

}
