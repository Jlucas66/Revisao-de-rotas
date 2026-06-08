package br.com.together.controller;

import br.com.together.dto.ConfiguracaoVisibilidadeDTO;
import br.com.together.exception.RegraNegocioException;
import br.com.together.model.Usuaria;
import br.com.together.request.AtualizarConfiguracaoVisibilidadeRequest;
import br.com.together.service.ConfiguracaoVisibilidadeService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * CONTROLLER: Configuração de Visibilidade
 * 
 * Gerencia os endpoints de configurações de privacidade/visibilidade
 * da usuária autenticada.
 * 
 * Todos os endpoints requerem autenticação JWT obrigatória.
 * 
 * Responsabilidades:
 * 1. Validar autenticação (JWT)
 * 2. Extrair usuária autenticada
 * 3. Delegar lógica para Service
 * 4. Retornar resposta formatada
 * 5. Tratar exceções e erros
 * 
 * Endpoints:
 * - GET /users/me/visibility-settings → Buscar configurações
 * - PUT /users/me/visibility-settings → Atualizar configurações
 */
@RestController
@RequestMapping("/users/me/visibility-settings")
public class ConfiguracaoVisibilidadeController {

    @Autowired
    private ConfiguracaoVisibilidadeService configuracaoService;

    /**
     * ENDPOINT: Buscar Configurações de Visibilidade
     * 
     * Método: GET
     * Rota: /users/me/visibility-settings
     * Autenticação: JWT obrigatório
     * 
     * ===== DESCRIÇÃO =====
     * Retorna as configurações de privacidade/visibilidade da usuária autenticada.
     * Se não existirem configurações, cria automaticamente com valores padrão.
     * 
     * ===== AUTENTICAÇÃO =====
     * O @AuthenticationPrincipal extrai automaticamente a usuária do JWT.
     * Se não autenticada, Spring Security retorna 401.
     * 
     * ===== RESPONSE 200 OK =====
     * Configurações atuais da usuária:
     * {
     *   "id": "uuid-da-config",
     *   "visibilidadePerfil": "RESTRITA",
     *   "bio": "AMIGAS",
     *   "foto": "AMIGAS",
     *   "telefone": "NINGUEM",
     *   "idade": "AMIGAS",
     *   "exibirAvaliacao": true,
     *   "exibirConexoesComuns": true,
     *   "exibirTrajetosCompartilhados": false,
     *   "compartilharLocalizacaoImprecisa": true
     * }
     * 
     * ===== RESPONSE 401 UNAUTHORIZED =====
     * Sem token JWT válido
     * 
     * ===== RESPONSE 404 NOT FOUND =====
     * Usuária não encontrada
     * 
     * @param usuaria Usuária autenticada (extraída do JWT)
     * @return ResponseEntity com ConfiguracaoVisibilidadeDTO
     */
    @GetMapping
    public ResponseEntity<ConfiguracaoVisibilidadeDTO> obterConfiguracoes(
            @AuthenticationPrincipal Usuaria usuaria
    ) {
        if (usuaria == null) {
            throw new RegraNegocioException("Autenticação necessária.");
        }

        ConfiguracaoVisibilidadeDTO configuracoes = 
                configuracaoService.obterConfiguracaoVisibilidade(usuaria.getId());
        
        return ResponseEntity.ok(configuracoes);
    }

    /**
     * ENDPOINT: Atualizar Configurações de Visibilidade
     * 
     * Método: PUT
     * Rota: /users/me/visibility-settings
     * Autenticação: JWT obrigatório
     * 
     * ===== DESCRIÇÃO =====
     * Atualiza as preferências de privacidade/visibilidade da usuária autenticada.
     * Todas as configurações são aplicadas imediatamente.
     * 
     * ===== VALIDAÇÕES =====
     * A Service valida:
     * 1. Visibilidade do perfil (PUBLICA, RESTRITA, PRIVADA) - obrigatório
     * 2. Visibilidade de campos (TODAS, AMIGAS, NINGUEM) - obrigatório para cada:
     *    - bio (descrição da usuária)
     *    - foto (foto de perfil)
     *    - telefone (número de telefone)
     *    - idade (data de nascimento)
     * 3. Flags booleanos - obrigatórios:
     *    - exibirAvaliacao: Mostrar estrelas e avaliações
     *    - exibirConexoesComuns: Mostrar amigas em comum
     *    - exibirTrajetosCompartilhados: Mostrar rotas compartilhadas
     *    - compartilharLocalizacaoImprecisa: Compartilhar localização no mapa
     * 
     * ===== REQUEST BODY =====
     * {
     *   "visibilidadePerfil": "RESTRITA",
     *   "bio": "AMIGAS",
     *   "foto": "AMIGAS",
     *   "telefone": "NINGUEM",
     *   "idade": "AMIGAS",
     *   "exibirAvaliacao": true,
     *   "exibirConexoesComuns": false,
     *   "exibirTrajetosCompartilhados": false,
     *   "compartilharLocalizacaoImprecisa": true
     * }
     * 
     * ===== RESPONSE 200 OK =====
     * Configurações atualizadas com sucesso:
     * {
     *   "id": "uuid-da-config",
     *   "visibilidadePerfil": "RESTRITA",
     *   "bio": "AMIGAS",
     *   "foto": "AMIGAS",
     *   "telefone": "NINGUEM",
     *   "idade": "AMIGAS",
     *   "exibirAvaliacao": true,
     *   "exibirConexoesComuns": false,
     *   "exibirTrajetosCompartilhados": false,
     *   "compartilharLocalizacaoImprecisa": true
     * }
     * 
     * ===== RESPONSE 400 BAD REQUEST =====
     * Dados inválidos:
     * - Campo obrigatório ausente
     * - Enum inválido
     * - Valor booleano nulo
     * 
     * Exemplos de erro:
     * {
     *   "mensagem": "A visibilidade do perfil é obrigatória."
     * }
     * 
     * ===== RESPONSE 401 UNAUTHORIZED =====
     * Sem token JWT válido
     * 
     * ===== RESPONSE 404 NOT FOUND =====
     * Usuária não encontrada
     * 
     * ===== CARACTERÍSTICA: APLICAÇÃO IMEDIATA =====
     * As configurações são aplicadas imediatamente:
     * - Perfil aparece/desaparece do mapa dependendo da visibilidade
     * - Informações são filtradas em consultas de outros usuários
     * - Localização no mapa é ofuscada se compartilharLocalizacaoImprecisa=true
     * 
     * @param usuaria Usuária autenticada (extraída do JWT)
     * @param request Dados com novas configurações
     * @return ResponseEntity com ConfiguracaoVisibilidadeDTO atualizado
     */
    @PutMapping
    public ResponseEntity<ConfiguracaoVisibilidadeDTO> atualizarConfiguracoes(
            @AuthenticationPrincipal Usuaria usuaria,
            @Valid @RequestBody AtualizarConfiguracaoVisibilidadeRequest request
    ) {
        if (usuaria == null) {
            throw new RegraNegocioException("Autenticação necessária.");
        }

        ConfiguracaoVisibilidadeDTO configuracoes = 
                configuracaoService.atualizarConfiguracaoVisibilidade(
                        usuaria.getId(),
                        request
                );
        
        return ResponseEntity.ok(configuracoes);
    }
}
