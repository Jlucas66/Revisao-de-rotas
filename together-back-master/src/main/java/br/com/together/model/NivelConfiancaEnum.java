package br.com.together.model;

/**
 * Enum que representa o nível de confiança de um relato baseado no volume
 * de confirmações vs denúncias.
 *
 * Fórmula: (confirmacoes - denuncias) / (confirmacoes + denuncias) * 100
 * - >= 70%: ALTO (maioria confirma)
 * - >= 30%: MEDIO (equilibrado, mas mais confirmações)
 * - >= -30%: BAIXO (equilibrado, mas mais denúncias)
 * - < -30%: CRITICO (maioria denuncia)
 */
public enum NivelConfiancaEnum {
    CRITICO("Crítico - Maioria denuncia"),
    BAIXO("Baixo - Mais denúncias que confirmações"),
    MEDIO("Médio - Equilibrado"),
    ALTO("Alto - Maioria confirma");

    private final String descricao;

    NivelConfiancaEnum(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
