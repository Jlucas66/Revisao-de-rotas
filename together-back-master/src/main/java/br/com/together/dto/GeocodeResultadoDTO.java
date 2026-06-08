package br.com.together.dto;

import java.math.BigDecimal;

/**
 * DTO para resultado de busca de geocodificação.
 * Retorna um local encontrado com suas coordenadas.
 */
public class GeocodeResultadoDTO {
    
    private String nomeLocal;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private String endereco;
    private String pais;
    private String estado;
    private String cidade;

    public GeocodeResultadoDTO() {}

    public GeocodeResultadoDTO(String nomeLocal, BigDecimal latitude, BigDecimal longitude, 
                                String endereco, String pais, String estado, String cidade) {
        this.nomeLocal = nomeLocal;
        this.latitude = latitude;
        this.longitude = longitude;
        this.endereco = endereco;
        this.pais = pais;
        this.estado = estado;
        this.cidade = cidade;
    }

    public String getNomeLocal() { return nomeLocal; }
    public void setNomeLocal(String nomeLocal) { this.nomeLocal = nomeLocal; }

    public BigDecimal getLatitude() { return latitude; }
    public void setLatitude(BigDecimal latitude) { this.latitude = latitude; }

    public BigDecimal getLongitude() { return longitude; }
    public void setLongitude(BigDecimal longitude) { this.longitude = longitude; }

    public String getEndereco() { return endereco; }
    public void setEndereco(String endereco) { this.endereco = endereco; }

    public String getPais() { return pais; }
    public void setPais(String pais) { this.pais = pais; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public String getCidade() { return cidade; }
    public void setCidade(String cidade) { this.cidade = cidade; }
}
