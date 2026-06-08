package br.com.together.dto.response;

import br.com.together.dto.SolicitacaoAmizadeDTO;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ListaSolicitacoesResponse(
        String mensagem,
        List<SolicitacaoAmizadeDTO> items
) {}