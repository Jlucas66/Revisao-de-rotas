package br.com.together.dto.response;

import br.com.together.dto.RotaSeguraDTO;

import java.util.List;

public record PlanejarRotaSeguraResponse(List<RotaSeguraDTO> items) {}