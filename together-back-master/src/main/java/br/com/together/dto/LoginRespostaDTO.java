package br.com.together.dto;

public record LoginRespostaDTO(
        String token,
        UsuariaDTO usuariaDTO
) {
}
