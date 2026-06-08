package br.com.together.dto;

import java.time.OffsetDateTime;

public record ConexaoDTO(
        String id,
        String usuariaId,
        String nome,
        String fotoUrl,
        String ultimaInteracao,
        OffsetDateTime horarioUltimaInteracao,
        Integer mensagensNaoLidas
) {}