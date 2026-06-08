package br.com.together.controller;

import br.com.together.dto.*;
import br.com.together.exception.*;
import br.com.together.model.*;
import br.com.together.repository.*;
import br.com.together.request.*;
import br.com.together.service.*;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/usuaria")
public class UsuariaController {

    @Autowired
    private UsuariaService usuariaService;

    @GetMapping("/{id}")
    public ResponseEntity<UsuariaDTO> retornarMulher(@PathVariable String id) {
        return usuariaService.retornarMulher(id);
    }

    @GetMapping("/all")
    public ResponseEntity<PaginacaoDTO<UsuariaDTO>> listarMulheres(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction,
            @RequestParam(defaultValue = "") String nomeFiltro
    ) {
        PaginacaoDTO<UsuariaDTO> pagina =
                usuariaService.listarMulheres(nomeFiltro, page, size, sortBy, direction);

        return ResponseEntity.ok(pagina);
    }

    //para teste e visualização - não documentar
    @GetMapping("/view/{id}")
    public ResponseEntity<String> visualizarUsuaria(@PathVariable String id) {
        return usuariaService.visualizarUsuaria(id);
    }

    @PatchMapping(value = "/profile/foto", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<MensagemRespostaDTO> atualizarFoto(
            @AuthenticationPrincipal Usuaria usuaria,
            @RequestParam("foto") MultipartFile foto
    ) {
        if (usuaria == null) {
            throw new RegraNegocioException("Autenticação necessária.");
        }

        MensagemRespostaDTO resposta = usuariaService.atualizarFotoPerfil(usuaria.getId(), foto);
        return ResponseEntity.ok(resposta);
    }
    
    @PostMapping("/delete-account")
    public ResponseEntity<Map<String, String>> excluirConta(
            @RequestBody @Valid ExcluirContaRequest request,
            @RequestHeader("Authorization") String token) {
        
        if (token == null || !token.startsWith("Bearer ")) {
            throw new RegraNegocioException("Token inválido.");
        }
        
        usuariaService.excluirConta(request, token);
        return ResponseEntity.ok(Map.of("mensagem", "Conta excluída com sucesso."));
    }

    /**
     * ENDPOINT: Atualizar Perfil da Usuária Autenticada
     * 
     * Rota: PUT /usuaria/profile
     * Autenticação: JWT obrigatório
     * 
     * O @AuthenticationPrincipal extrai automaticamente a usuária autenticada do JWT.
     * Passamos apenas o ID da usuária para a service.
     * 
     * @param usuaria Usuária autenticada (extraída do JWT pelo Spring Security)
     * @param request Dados a atualizar (nome, bio, telefone, fotoUrl)
     * @return Mensagem de sucesso ou erro
     */
    @PutMapping("/profile")
    public ResponseEntity<MensagemRespostaDTO> atualizarPerfil(
            @AuthenticationPrincipal Usuaria usuaria,
            @RequestBody AtualizarPerfilRequest request
    ) {
        // Se usuária não está autenticada, Spring Security automaticamente retorna 401
        if (usuaria == null) {
            throw new RegraNegocioException("Autenticação necessária.");
        }

        // Chama a service passando o ID da usuária autenticada
        MensagemRespostaDTO resposta = usuariaService.atualizarPerfil(usuaria.getId(), request);
        return ResponseEntity.ok(resposta);
    }

    /**
     * ENDPOINT: Alterar Senha da Usuária Autenticada
     * 
     * Rota: PUT /usuaria/change-password
     * Autenticação: JWT obrigatório
     * 
     * O @AuthenticationPrincipal extrai automaticamente a usuária autenticada do JWT.
     * Validações ocorrem na service (senha atual correta, nova senha válida, etc).
     * 
     * @param usuaria Usuária autenticada (extraída do JWT pelo Spring Security)
     * @param request Dados de alteração de senha (senhaAtual, novaSenha, confirmacaoSenha)
     * @return Mensagem de sucesso ou erro
     */
    @PutMapping("/change-password")
    public ResponseEntity<MensagemRespostaDTO> alterarSenha(
            @AuthenticationPrincipal Usuaria usuaria,
            @RequestBody AlterarSenhaRequest request
    ) {
        // Se usuária não está autenticada, Spring Security automaticamente retorna 401
        if (usuaria == null) {
            throw new RegraNegocioException("Autenticação necessária.");
        }

        // Chama a service passando o ID da usuária autenticada
        MensagemRespostaDTO resposta = usuariaService.alterarSenha(usuaria.getId(), request);
        return ResponseEntity.ok(resposta);
    }

}