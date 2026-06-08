package br.com.together.dto;

import br.com.together.model.Usuaria;
import br.com.together.model.StatusConta;

import java.time.*;

public record UsuariaDTO(
        String id,
        String nome,
        String email,
        String telefone,
        String bio,
        String fotoPerfil,
        Boolean isMulher,
        LocalDate dataNascimento,
        LocalDateTime dataCadastro,
        LocalDateTime modificacaoConta,
        Double estrelas,
        Integer quantidadeAvaliacoes,
        Integer quantidadeViagens,
        StatusConta statusConta,
        String cpf
) {
    public UsuariaDTO(Usuaria usuaria) {
        this (
                usuaria.getId(),
                usuaria.getNome(),
                usuaria.getEmail(),
                usuaria.getTelefone(),
                usuaria.getBio(),
                usuaria.getFotoPerfil(),
                usuaria.getIsMulher(),
                usuaria.getDataNascimento(),
                usuaria.getDataCadastro(),
                usuaria.getModificacaoConta(),
                usuaria.getEstrelas(),
                usuaria.getQuantidadeAvaliacoes(),
                usuaria.getQuantidadeViagens(),
                usuaria.getStatusConta(),
                mascararCpf(usuaria.getCpf())
        );
    }

    private static String mascararCpf(String cpf) {
        if (cpf == null || cpf.length() < 11) return null;

        String digits = cpf.replaceAll("[^0-9]", "");
        if (digits.length() != 11) return null;
        return digits.substring(0, 3) + ".***.***-" + digits.substring(9, 11);
    }
}