package br.com.together.dto.response;

import br.com.together.dto.UsuariaBuscaDTO;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record BuscaUsuariasResponse(
        String mensagem,
        List<UsuariaBuscaDTO> items
) {}