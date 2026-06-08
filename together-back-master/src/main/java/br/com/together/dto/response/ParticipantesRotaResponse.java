package br.com.together.dto.response;

import br.com.together.dto.ParticipacaoResumoDTO;

import java.util.List;

public record ParticipantesRotaResponse(
        List<ParticipacaoResumoDTO> items,
        String mensagem
) {
    /**
     * Construtor para lista com items e sem mensagem
     */
    public ParticipantesRotaResponse(List<ParticipacaoResumoDTO> items) {
        this(items, null);
    }

    /**
     * Construtor para lista vazia com mensagem
     */
    public ParticipantesRotaResponse(String mensagem) {
        this(List.of(), mensagem);
    }
}
