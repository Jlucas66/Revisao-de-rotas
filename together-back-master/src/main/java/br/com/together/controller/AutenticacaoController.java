package br.com.together.controller;

import br.com.together.dto.*;
import br.com.together.request.*;
import br.com.together.service.*;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AutenticacaoController {

    @Autowired
    private AutenticacaoService autenticacaoService;

    @Autowired
    private LogoutService logoutService;

    @PostMapping(value = "/register", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<String> cadastrarMulher(
            @ModelAttribute @Valid UsuariaCadastroRequest mulher
    ) {
        autenticacaoService.cadastrarMulher(mulher);
        return ResponseEntity.ok("Cadastro realizado com sucesso! Verifique seu email para ativar a conta.");
    }

    @PostMapping(value = "/register-sem-email", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> cadastrarMulherSemConfEmail(
            @ModelAttribute @Valid UsuariaCadastroRequest mulher
    ) {
        autenticacaoService.cadastrarMulherSemConfEmail(mulher);
        return ResponseEntity.ok(mulher);
    }

    @PostMapping("/reenviar-confirmacao-cadastro")
    public ResponseEntity<String> reenviar(@RequestParam String email) {
        autenticacaoService.reenviarCodigo(email);
        return ResponseEntity.ok("Novo código enviado para o seu email.");
    }

    @PostMapping("/confirmar")
    public ResponseEntity<String> confirmarEmail(@RequestBody @Valid ValidarCodigoRequest request) {
        autenticacaoService.confirmarCadastro(request.getEmail(), request.getCodigo());
        return ResponseEntity.ok("Conta ativada com sucesso! Você já pode fazer login.");
    }

    @PostMapping("/login")
    public ResponseEntity<LoginRespostaDTO> login(@RequestBody @Valid UsuariaLoginRequest request) {
        LoginRespostaDTO response = autenticacaoService.logarMulher(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<RecuperacaoSenhaDTO> solicitarRecuperacao(@RequestParam String email) {
        autenticacaoService.solicitarRecuperacaoSenha(email);
        return ResponseEntity.ok(new RecuperacaoSenhaDTO("Código enviado para o e-mail informado."));
    }

    @PostMapping("/verify-code")
    public ResponseEntity<RecuperacaoSenhaDTO> validarCodigo(@RequestBody @Valid ValidarCodigoRequest request) {
        autenticacaoService.validarCodigoRecuperacao(request);
        return ResponseEntity.ok(new RecuperacaoSenhaDTO("Código validado com sucesso."));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<RecuperacaoSenhaDTO> redefinirSenha(@RequestBody @Valid RedefinirSenhaRequest request) {
        autenticacaoService.redefinirSenha(request);
        return ResponseEntity.ok(new RecuperacaoSenhaDTO("Senha redefinida com sucesso!"));
    }

    @PostMapping("/logout")
    public ResponseEntity<LogoutRespostaDTO> logout(@RequestHeader("Authorization") String token) {
        logoutService.realizarLogout(token);
        return ResponseEntity.ok(new LogoutRespostaDTO("Logout realizado com sucesso."));
    }

    @GetMapping("/verificar-cpf")
    public ResponseEntity<Map<String, Boolean>> verificarCpf(@RequestParam String cpf) {
        boolean existe = autenticacaoService.cpfJaCadastrado(cpf);
        return ResponseEntity.ok(Map.of("existe", existe));
    }

    @GetMapping("/verificar-email")
    public ResponseEntity<Map<String, Boolean>> verificarEmail(@RequestParam String email) {
        boolean existe = autenticacaoService.emailJaCadastrado(email);
        return ResponseEntity.ok(Map.of("existe", existe));
    }
}
