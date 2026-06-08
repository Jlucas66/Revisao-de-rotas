package br.com.together.dto;

import br.com.together.model.NivelConfiancaEnum;

/**
 * DTO retornado após registrar uma reação a um relato.
 * Contém os contadores atualizados e o nível de confiança do relato.
 */
public record ReacaoRelatoRespostaDTO(
        String reportId,
        long quantidadeConfirmacoes,
        long quantidadeDenuncias,
        NivelConfiancaEnum nivelConfianca
) {}
