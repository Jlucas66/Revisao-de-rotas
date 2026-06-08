package br.com.together.dto;

import java.time.OffsetDateTime;

public record SolicitacaoAmizadeDTO(
        String id,
        String solicitanteId,
        String nome,
        String fotoUrl,
        OffsetDateTime dataSolicitacao
) {}