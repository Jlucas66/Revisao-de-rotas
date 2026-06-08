package br.com.together.controller;

import br.com.together.dto.ConfiguracaoNotificacaoDTO;
import br.com.together.exception.RegraNegocioException;
import br.com.together.model.Usuaria;
import br.com.together.request.AtualizarConfiguracaoNotificacaoRequest;
import br.com.together.service.ConfiguracaoNotificacaoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * CONTROLLER: Configuração de Notificações
 *
 * Gerencia as preferências de notificações da usuária autenticada.
 * Todos os endpoints requerem autenticação via JWT.
 *
 * Endpoints:
 * - GET /users/me/notification-settings → Buscar configurações
 * - PUT /users/me/notification-settings → Atualizar configurações
 */
@RestController
@RequestMapping("/users/me/notification-settings")
public class ConfiguracaoNotificacaoController {

    @Autowired
    private ConfiguracaoNotificacaoService configuracaoService;

    /**
     * ENDPOINT: Buscar Configurações de Notificação
     *
     * Rota: GET /users/me/notification-settings
     * Autenticação: JWT obrigatório
     *
     * Retorna as configurações de notificação da usuária autenticada.
     * Se não existirem configurações, cria uma com valores padrão automaticamente.
     *
     * Response 200:
     * {
     *   "id": "uuid",
     *   "tipoAlerta": "TODOS",
     *   "tiposPersonalizados": [],
     *   "raioAlcanceMetros": 5000,
     *   "silenciarGrupos": false,
     *   "silenciarContatos": false
     * }
     *
     * Response 401: Não autenticada
     * Response 404: Usuária não encontrada
     *
     * @param usuaria Usuária autenticada (extraída do JWT)
     * @return Configurações de notificação em DTO
     */
    @GetMapping
    public ResponseEntity<ConfiguracaoNotificacaoDTO> obterConfiguracoes(
            @AuthenticationPrincipal Usuaria usuaria
    ) {
        if (usuaria == null) {
            throw new RegraNegocioException("Autenticação necessária.");
        }

        ConfiguracaoNotificacaoDTO configuracoes = configuracaoService.obterConfiguracaoNotificacao(usuaria.getId());
        return ResponseEntity.ok(configuracoes);
    }

    /**
     * ENDPOINT: Atualizar Configurações de Notificação
     *
     * Rota: PUT /users/me/notification-settings
     * Autenticação: JWT obrigatório
     *
     * Atualiza as preferências de notificação da usuária autenticada.
     * Valida:
     * - Tipo de alerta (TODOS, PERSONALIZADO, NENHUM)
     * - Tipos personalizados (se tipo for PERSONALIZADO)
     * - Raio de alcance (100-50000 metros)
     * - Silenciamento de grupos e contatos
     *
     * Request Body:
     * {
     *   "tipoAlerta": "PERSONALIZADO",
     *   "tiposPersonalizados": ["ASSALTO", "ASSEDIO"],
     *   "raioAlcanceMetros": 1500,
     *   "silenciarGrupos": true,
     *   "silenciarContatos": false
     * }
     *
     * Response 200: Configurações atualizadas com sucesso
     * {
     *   "id": "uuid",
     *   "tipoAlerta": "PERSONALIZADO",
     *   "tiposPersonalizados": ["ASSALTO", "ASSEDIO"],
     *   "raioAlcanceMetros": 1500,
     *   "silenciarGrupos": true,
     *   "silenciarContatos": false
     * }
     *
     * Response 400: Dados inválidos
     * Response 401: Não autenticada
     * Response 404: Usuária não encontrada
     *
     * @param usuaria Usuária autenticada (extraída do JWT)
     * @param request Dados para atualizar as configurações
     * @return Configurações atualizadas em DTO
     */
    @PutMapping
    public ResponseEntity<ConfiguracaoNotificacaoDTO> atualizarConfiguracoes(
            @AuthenticationPrincipal Usuaria usuaria,
            @Valid @RequestBody AtualizarConfiguracaoNotificacaoRequest request
    ) {
        if (usuaria == null) {
            throw new RegraNegocioException("Autenticação necessária.");
        }

        ConfiguracaoNotificacaoDTO configuracoes = configuracaoService.atualizarConfiguracaoNotificacao(
                usuaria.getId(),
                request
        );
        return ResponseEntity.ok(configuracoes);
    }
}
