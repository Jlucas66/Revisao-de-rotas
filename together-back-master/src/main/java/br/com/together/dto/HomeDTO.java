package br.com.together.dto;

import java.util.List;

public record HomeDTO(
        UsuariaResumoDTO usuaria,
        List<EnderecoRecenteDTO> enderecosRecentes,
        List<AtalhoDTO> atalhos,
        List<SecaoInformativaDTO> secoesInformativas
) {}