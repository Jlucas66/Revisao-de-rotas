package br.com.together.controller;

import br.com.together.dto.response.*;
import br.com.together.exception.MapaIndisponivelException;
import br.com.together.exception.RegraNegocioException;
import br.com.together.model.CamadaMapaEnum;
import br.com.together.model.Usuaria;
import br.com.together.request.FiltroMapaRequest;
import br.com.together.service.MapaService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/map")
public class MapaController {

    @Autowired
    private MapaService mapaService;

    private static final Logger log = LoggerFactory.getLogger(MapaController.class);

    @GetMapping("/occurrences")
    public ResponseEntity<OcorrenciasResponse> ocorrencias(
            @AuthenticationPrincipal Usuaria usuaria,
            @Valid FiltroMapaRequest filtro
    ) {
        if (usuaria == null) throw new RegraNegocioException("Autenticação necessária.");
        try {
            return ResponseEntity.ok(new OcorrenciasResponse(mapaService.buscarOcorrencias(filtro)));
        } catch (IllegalArgumentException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new MapaIndisponivelException();
        }
    }

    @GetMapping("/heatmap")
    public ResponseEntity<HeatmapResponse> heatmap(
            @AuthenticationPrincipal Usuaria usuaria,
            @Valid FiltroMapaRequest filtro
    ) {
        if (usuaria == null) throw new RegraNegocioException("Autenticação necessária.");
        try {
            return ResponseEntity.ok(new HeatmapResponse(mapaService.buscarHeatmap(filtro)));
        } catch (IllegalArgumentException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new MapaIndisponivelException();
        }
    }

    @GetMapping("/presence")
    public ResponseEntity<PresencaResponse> presenca(
            @AuthenticationPrincipal Usuaria usuaria,
            @Valid FiltroMapaRequest filtro
    ) {
        if (usuaria == null) throw new RegraNegocioException("Autenticação necessária.");
        try {
            return ResponseEntity.ok(new PresencaResponse(mapaService.buscarPresenca(filtro)));
        } catch (IllegalArgumentException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new MapaIndisponivelException();
        }
    }

    @GetMapping("/layers")
    public ResponseEntity<CamadasResponse> camadas(
            @AuthenticationPrincipal Usuaria usuaria,
            @Valid FiltroMapaRequest filtro
    ) {
        if (usuaria == null) throw new RegraNegocioException("Autenticação necessária.");
        if (filtro.getLayer() == null) throw new RegraNegocioException("O parâmetro 'layer' é obrigatório.");
        try {
            log.info("Requisição /map/layers | layer={} | usuaria={}", filtro.getLayer(), usuaria.getId());
            return ResponseEntity.ok(mapaService.buscarCamada(filtro.getLayer(), filtro));
        } catch (IllegalArgumentException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new MapaIndisponivelException();
        }
    }
    @GetMapping("/geocode/search")
    public ResponseEntity<?> buscarEnderecoGeocoding(@RequestParam String q) {
        if (q == null || q.isBlank()) return ResponseEntity.badRequest().body(java.util.Map.of("mensagem", "O termo de busca é obrigatório"));
        return ResponseEntity.ok(mapaService.buscarEnderecoPorTexto(q));
    }
}