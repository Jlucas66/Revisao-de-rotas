package br.com.together.dto;

import br.com.together.model.PreferenciaRota;

import java.util.List;

public record RotaSeguraDTO(
        String id,
        String nome,
        String nivelSeguranca,
        int pontuacaoSeguranca,
        int tempoEstimado,
        double distanciaEstimada,
        String polyline,
        int quantidadeRelatosProximos,
        int quantidadeAreasRisco,
        List<AlertaRotaDTO> alertas,
        List<String> recomendacoes,
        PreferenciaRota preferencia
) {
    public RotaSeguraDTO comId(String novoId) {
        return new RotaSeguraDTO(novoId, nome, nivelSeguranca, pontuacaoSeguranca,
                tempoEstimado, distanciaEstimada, polyline, quantidadeRelatosProximos,
                quantidadeAreasRisco, alertas, recomendacoes, preferencia);
    }
}