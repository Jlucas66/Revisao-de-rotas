package br.com.together.dto;
import java.time.OffsetDateTime;

public record ConviteDetalheDTO(
        String conviteId, String rotaId, String statusConvite, String nomeRota,
        String origem, String destino, OffsetDateTime horarioPartida,
        Integer tempoEstimado, Double distanciaEstimada,
        PontoEncontroConviteDTO pontoEncontro, OffsetDateTime expiraEm
) {
    public record PontoEncontroConviteDTO(
            String nomeLocal, java.math.BigDecimal latitude, java.math.BigDecimal longitude,
            String endereco, Boolean igualAoInicioDaRota, OffsetDateTime atualizadoEm
    ) {}
}