package br.com.together.controller;

import br.com.together.dto.*;
import br.com.together.exception.RegraNegocioException;
import br.com.together.model.OrdenacaoRelatoEnum;
import br.com.together.model.TipoInteracaoEnum;
import br.com.together.model.TipoRelatoEnum;
import br.com.together.model.Usuaria;
import br.com.together.request.CriarRelatoRequest;
import br.com.together.request.FiltroRelatoNearbyRequest;
import br.com.together.request.InteracaoRelatoRequest;
import br.com.together.request.ConfirmacaoRelatoRequest;
import br.com.together.service.RelatoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/reports")
public class RelatoController {

    @Autowired
    private RelatoService relatoService;

    @PostMapping
    public ResponseEntity<RelatoCriadoDTO> criarRelato(
            @RequestBody @Valid CriarRelatoRequest request,
            @AuthenticationPrincipal Usuaria usuaria
    ) {
        if (usuaria == null) throw new RegraNegocioException("Autenticação necessária.");
        return ResponseEntity.status(HttpStatus.CREATED).body(relatoService.criarRelato(request, usuaria));
    }

    @GetMapping
    public ResponseEntity<PaginacaoDTO<RelatoDTO>> listarTodosRelatos(
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "10") int tamanho
    ) {
        return ResponseEntity.ok(relatoService.listarTodosRelatos(pagina, tamanho));
    }

    @GetMapping("/meus")
    public ResponseEntity<PaginacaoDTO<RelatoDTO>> listarRelatosDaUsuaria(
            @AuthenticationPrincipal Usuaria usuaria,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "10") int tamanho
    ) {
        if (usuaria == null) throw new RegraNegocioException("Autenticação necessária.");
        return ResponseEntity.ok(relatoService.listarRelatosDaUsuaria(usuaria, pagina, tamanho));
    }

    @GetMapping("/{relatoId}")
    public ResponseEntity<RelatoDTO> buscarRelatoPorId(@PathVariable String relatoId) {
        return ResponseEntity.ok(relatoService.buscarRelatoPorId(relatoId));
    }

    @GetMapping("/raio")
    public ResponseEntity<PaginacaoDTO<RelatoDTO>> buscarRelatosPorRaio(
            @RequestParam BigDecimal latitudeMin,
            @RequestParam BigDecimal latitudeMax,
            @RequestParam BigDecimal longitudeMin,
            @RequestParam BigDecimal longitudeMax,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "10") int tamanho
    ) {
        return ResponseEntity.ok(
                relatoService.buscarRelatosPorRaio(latitudeMin, latitudeMax, longitudeMin, longitudeMax, pagina, tamanho)
        );
    }

    @DeleteMapping("/{relatoId}")
    public ResponseEntity<Void> deletarRelato(
            @PathVariable String relatoId,
            @AuthenticationPrincipal Usuaria usuaria
    ) {
        if (usuaria == null) throw new RegraNegocioException("Autenticação necessária.");
        relatoService.deletarRelato(relatoId, usuaria);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/nearby")
    public ResponseEntity<List<RelatoNearbyDTO>> buscarProximos(
            @AuthenticationPrincipal Usuaria usuaria,
            @Valid FiltroRelatoNearbyRequest filtro
    ) {
        if (usuaria == null) throw new RegraNegocioException("Autenticação necessária.");
        try {
            return ResponseEntity.ok(relatoService.buscarProximos(filtro));
        } catch (IllegalArgumentException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new RegraNegocioException("Não foi possível carregar as informações da ocorrência.");
        }
    }

    @GetMapping("/{relatoId}/feedback-summary")
    public ResponseEntity<RelatoDetalheDTO> buscarDetalhe(
            @AuthenticationPrincipal Usuaria usuaria,
            @PathVariable String relatoId
    ) {
        if (usuaria == null) throw new RegraNegocioException("Autenticação necessária.");
        try {
            return ResponseEntity.ok(relatoService.buscarDetalhe(relatoId));
        } catch (RegraNegocioException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new RegraNegocioException("Não foi possível carregar as informações da ocorrência.");
        }
    }

    @PostMapping("/{relatoId}/feedback")
    public ResponseEntity<ReacaoRelatoRespostaDTO> interagirComRelato(
            @PathVariable String relatoId,
            @RequestBody @Valid InteracaoRelatoRequest request,
            @AuthenticationPrincipal Usuaria usuaria
    ) {
        if (usuaria == null) throw new RegraNegocioException("Autenticação necessária.");
        
        ReacaoRelatoRespostaDTO response = relatoService.registrarInteracao(relatoId, request, usuaria);
        
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/reactions")
    public ResponseEntity<ReacaoRelatoRespostaDTO> confirmarRelato(
            @PathVariable("id") String relatoId,
            @RequestBody @Valid ConfirmacaoRelatoRequest body,
            @AuthenticationPrincipal Usuaria usuaria
    ) {
        if (usuaria == null) throw new RegraNegocioException("Autenticação necessária.");
        
        InteracaoRelatoRequest request = new InteracaoRelatoRequest(TipoInteracaoEnum.CONFIRMACAO, null);
        ReacaoRelatoRespostaDTO response = relatoService.registrarInteracao(relatoId, request, usuaria);
        
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/denunciations")
    public ResponseEntity<ReacaoRelatoRespostaDTO> denunciarRelato(
            @PathVariable("id") String relatoId,
            @RequestBody Map<String, String> body,
            @AuthenticationPrincipal Usuaria usuaria
    ) {
        if (usuaria == null) throw new RegraNegocioException("Autenticação necessária.");
        
        String motivo = body.get("motivo");
        InteracaoRelatoRequest request = new InteracaoRelatoRequest(TipoInteracaoEnum.DENUNCIA, motivo);
        ReacaoRelatoRespostaDTO response = relatoService.registrarInteracao(relatoId, request, usuaria);
        
        return ResponseEntity.ok(response);
    }

    // Endpoint da Listagem de Ocorrências (Task UC50)
    @GetMapping("/list")
    public ResponseEntity<PaginacaoDTO<RelatoListagemDTO>> listarRelatosProximos(
            @AuthenticationPrincipal Usuaria usuaria,
            @RequestParam double latitude,
            @RequestParam double longitude,
            @RequestParam double raio,
            @RequestParam(required = false) TipoRelatoEnum tipo,
            @RequestParam(defaultValue = "DATE") OrdenacaoRelatoEnum ordenacao,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        if (usuaria == null) {
            throw new RegraNegocioException("Autenticação necessária.");
        }
        
        try {
            PaginacaoDTO<RelatoListagemDTO> listagem = relatoService.listarOcorrenciasProximas(
                    latitude, longitude, raio, tipo, ordenacao, page, size
            );
            return ResponseEntity.ok(listagem);
        } catch (RegraNegocioException ex) {
            throw ex; // Lança a exceção de negócio específica ("Nenhum relato encontrado...")
        } catch (Exception ex) {
            throw new RegraNegocioException("Não foi possível carregar os relatos.");
        }
    }
}