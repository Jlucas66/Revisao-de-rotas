package br.com.together.dto.response;

import br.com.together.dto.ItemHeatmapDTO;
import br.com.together.model.CamadaMapaEnum;

import java.util.List;

public record CamadasResponse(
        CamadaMapaEnum layer,
        List<ItemHeatmapDTO> heatmap
) {}