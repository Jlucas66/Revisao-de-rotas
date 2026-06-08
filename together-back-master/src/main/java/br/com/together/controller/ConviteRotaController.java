package br.com.together.controller;

import br.com.together.dto.ConviteDetalheDTO;
import br.com.together.exception.RegraNegocioException;
import br.com.together.service.RotaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/routes/invites")
public class ConviteRotaController {

    @Autowired
    private RotaService rotaService;

    @GetMapping("/{inviteId}")
    public ResponseEntity<?> consultarConvite(@PathVariable String inviteId) {
        try {
            ConviteDetalheDTO dto = rotaService.consultarConvite(inviteId);
            return ResponseEntity.ok(dto);
        } catch (RegraNegocioException ex) {
            return ResponseEntity.badRequest().body(Map.of("mensagem", ex.getMessage()));
        }
    }

    @PostMapping("/{inviteId}/accept")
    public ResponseEntity<?> aceitarConvite(@PathVariable String inviteId) {
        try {
            Map<String, Object> resposta = rotaService.aceitarConvite(inviteId);
            return ResponseEntity.ok(resposta);
        } catch (RegraNegocioException ex) {
            return ResponseEntity.badRequest().body(Map.of("mensagem", ex.getMessage()));
        }
    }

    @PostMapping("/{inviteId}/reject")
    public ResponseEntity<?> recusarConvite(@PathVariable String inviteId) {
        try {
            Map<String, Object> resposta = rotaService.recusarConvite(inviteId);
            return ResponseEntity.ok(resposta);
        } catch (RegraNegocioException ex) {
            return ResponseEntity.badRequest().body(Map.of("mensagem", ex.getMessage()));
        }
    }
}