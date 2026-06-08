package br.com.together.dto.response;

import br.com.together.dto.ConexaoDTO;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ListaConexoesResponse(
        String mensagem,
        List<ConexaoDTO> items
) {}