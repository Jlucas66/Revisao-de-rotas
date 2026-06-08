package br.com.together.dto.response;

import br.com.together.dto.PaginacaoDTO;
import br.com.together.dto.RotaProximaDTO;

public record RotasProximasResponse(
        PaginacaoDTO<RotaProximaDTO> items
) {}