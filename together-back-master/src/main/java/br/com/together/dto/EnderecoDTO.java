package br.com.together.dto;

import br.com.together.model.Endereco;

public record EnderecoDTO (
        String id,
        String logradouro,
        String numero,
        String bairro,
        String cidade,
        String estado,
        String pais,
        String cep
) {
    public EnderecoDTO (Endereco endereco) {
        this(
                endereco.getId(),
                endereco.getLogradouro(),
                endereco.getNumero(),
                endereco.getBairro(),
                endereco.getCidade(),
                endereco.getEstado(),
                endereco.getPais(),
                endereco.getCep()
        );
    }
}
