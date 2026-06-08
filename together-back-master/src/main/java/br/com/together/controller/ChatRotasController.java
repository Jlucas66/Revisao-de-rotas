package br.com.together.controller;

import br.com.together.dto.*;
import br.com.together.exception.*;
import br.com.together.model.Usuaria;
import br.com.together.request.*;
import br.com.together.service.ChatService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/routes/{id}/chat")
@RequiredArgsConstructor
public class ChatRotasController {

    private final ChatService chatService;

    @GetMapping("/messages")
    public ResponseEntity<?> listarMensagens(
            @PathVariable String id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "30") int size,
            @AuthenticationPrincipal Usuaria usuaria
    ) {
        try {
            Page<ChatMessageDTO> mensagens = chatService.listarMensagens(id, usuaria, page, size);
            return ResponseEntity.ok(mensagens);
        } catch (ParticipacaoNaoEncontradaException e) {
            log.warn("Acesso não autorizado ao chat: rotaId={}, usuariaId={}", id, usuaria.getId());
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("mensagem", "Você não tem permissão para acessar este chat"));
        } catch (Exception e) {
            log.error("Erro ao listar mensagens: rotaId={}, erro={}", id, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("mensagem", "Não foi possível carregar o histórico"));
        }
    }

    @PostMapping("/messages")
    public ResponseEntity<?> enviarMensagem(
            @PathVariable String id,
            @Valid @RequestBody SendMessageRequest request,
            @AuthenticationPrincipal Usuaria usuaria
    ) {
        try {
            ChatMessageDTO resposta = chatService.enviarMensagem(id, usuaria, request);
            return ResponseEntity.status(HttpStatus.CREATED).body(resposta);
        } catch (ChatArquivadoException e) {
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                    .body(Map.of("mensagem", "Esta rota foi encerrada"));
        } catch (ParticipacaoNaoEncontradaException e) {
            log.warn("Tentativa de envio sem permissão: rotaId={}, usuariaId={}", id, usuaria.getId());
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("mensagem", "Você não tem permissão para acessar este chat"));
        } catch (Exception e) {
            log.error("Falha no envio de mensagem: rotaId={}, usuariaId={}, erro={}",
                    id, usuaria.getId(), e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("mensagem", "Não foi possível enviar a mensagem"));
        }
    }

    @GetMapping("/status")
    public ResponseEntity<?> consultarStatus(
            @PathVariable String id,
            @AuthenticationPrincipal Usuaria usuaria
    ) {
        try {
            ChatStatusDTO status = chatService.consultarStatus(id, usuaria);
            return ResponseEntity.ok(status);
        } catch (ParticipacaoNaoEncontradaException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("mensagem", "Você não tem permissão para acessar este chat"));
        } catch (Exception e) {
            log.error("Erro ao consultar status do chat: rotaId={}, erro={}", id, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("mensagem", "Não foi possível consultar o status do chat"));
        }
    }
}