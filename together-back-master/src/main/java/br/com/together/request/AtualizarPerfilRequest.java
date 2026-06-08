package br.com.together.request;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AtualizarPerfilRequest {

    private String nome;
    private String bio;
    private String telefone;
    private String fotoUrl;

}
