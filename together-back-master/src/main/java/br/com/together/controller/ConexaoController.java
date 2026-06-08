package br.com.together.controller;

import br.com.together.dto.response.*;
import br.com.together.request.EnviarSolicitacaoRequest;
import br.com.together.service.ConexaoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class ConexaoController {

    @Autowired
    private ConexaoService conexaoService;

    @GetMapping("/connections")
    public ResponseEntity<ListaConexoesResponse> listarConexoes() {
        return ResponseEntity.ok(conexaoService.listarConexoes());
    }

    @GetMapping("/users/search")
    public ResponseEntity<BuscaUsuariasResponse> buscarUsuarias(@RequestParam String nome) {
        return ResponseEntity.ok(conexaoService.buscarUsuarias(nome));
    }

    @GetMapping("/connections/requests")
    public ResponseEntity<ListaSolicitacoesResponse> listarSolicitacoesRecebidas() {
        return ResponseEntity.ok(conexaoService.listarSolicitacoesRecebidas());
    }

    @PostMapping("/connections/requests")
    public ResponseEntity<MensagemResponse> enviarSolicitacao(
            @Valid @RequestBody EnviarSolicitacaoRequest request) {
        return ResponseEntity.ok(conexaoService.enviarSolicitacao(request));
    }

    @PatchMapping("/connections/requests/{requestId}/accept")
    public ResponseEntity<MensagemResponse> aceitarSolicitacao(@PathVariable String requestId) {
        return ResponseEntity.ok(conexaoService.aceitarSolicitacao(requestId));
    }

    @PatchMapping("/connections/requests/{requestId}/reject")
    public ResponseEntity<MensagemResponse> recusarSolicitacao(@PathVariable String requestId) {
        return ResponseEntity.ok(conexaoService.recusarSolicitacao(requestId));
    }

    @DeleteMapping("/connections/{connectionId}")
    public ResponseEntity<MensagemResponse> removerConexao(@PathVariable String connectionId) {
        return ResponseEntity.ok(conexaoService.removerConexao(connectionId));
    }
}