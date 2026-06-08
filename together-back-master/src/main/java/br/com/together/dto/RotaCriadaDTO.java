package br.com.together.dto;

import br.com.together.model.Rota;
import br.com.together.model.VisibilidadeRota;
import lombok.Getter;

@Getter
public class RotaCriadaDTO {

    private String id;
    private String nome;
    private Integer tempoEstimado;
    private Double distanciaEstimada;
    private VisibilidadeRota visibilidade;
    private String mensagem;

    public RotaCriadaDTO(Rota rota) {
        this.id = rota.getId();
        this.nome = rota.getNome();
        this.tempoEstimado = rota.getTempoEstimado();
        this.distanciaEstimada = rota.getDistanciaEstimada();
        this.visibilidade = rota.getVisibilidade();
        this.mensagem = "Rota criada com sucesso";
    }
}