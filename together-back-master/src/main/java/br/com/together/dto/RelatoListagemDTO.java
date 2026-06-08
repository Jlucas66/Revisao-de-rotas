package br.com.together.dto;

import br.com.together.model.TipoRelatoEnum;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record RelatoListagemDTO(
        String id,
        TipoRelatoEnum tipo,
        String descricao,
        OffsetDateTime horarioOcorrido,
        OffsetDateTime horarioEnvio,
        double distancia,           // Em KM
        long quantidadeConfirmacoes,
        long quantidadeDenuncias,
        BigDecimal latitude,
        BigDecimal longitude
) {}