package br.com.together.controller;

import br.com.together.dto.ParticipacaoResumoDTO;
import br.com.together.dto.ParticipacaoRotaDTO;
import br.com.together.dto.RotaCriadaDTO;
import br.com.together.dto.RotaDTO;
import br.com.together.dto.response.ParticipantesRotaResponse;
import br.com.together.dto.RotaProximaDTO;
import br.com.together.dto.PaginacaoDTO;
import br.com.together.dto.response.RotasProximasResponse;
import br.com.together.exception.RegraNegocioException;
import br.com.together.request.CriarRotaRequest;
import br.com.together.request.DenunciarRotaRequest;
import br.com.together.request.EditarRotaRequest;
import br.com.together.request.RotasProximasRequest;
import br.com.together.request.SolicitarParticipacaoRequest;
import br.com.together.service.RotaService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import br.com.together.dto.ConfiguracaoNotificacaoRotaDTO;
import br.com.together.request.AtualizarNotificacaoRotaRequest;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/routes")
public class RotaController {

    @Autowired
    private RotaService rotaService;

    @PostMapping
    public ResponseEntity<RotaCriadaDTO> criarRota(
            @RequestBody @Valid CriarRotaRequest request
    ) {
        RotaCriadaDTO resposta = rotaService.criarRota(request);
        return ResponseEntity.ok(resposta);
    }

    //UC23 - Visualizar rotas próximas disponíveis
    @GetMapping("/nearby")
    public ResponseEntity<?> visualizarRotasProximas(
            @Valid @ModelAttribute RotasProximasRequest request) {
        try {
            PaginacaoDTO<RotaProximaDTO> paginacao = rotaService.visualizarRotasProximasDisponiveis(request);

            Map<String, Object> respostaContrato = Map.of(
                    "items", paginacao.getConteudo(),
                    "page", paginacao.getPaginaAtual(),
                    "size", paginacao.getTamanhoPagina(),
                    "totalItems", paginacao.getTotalElementos()
            );

            return ResponseEntity.ok(respostaContrato);
        } catch (RegraNegocioException ex) {
            if (ex.getMessage().contains("Nenhuma rota encontrada")) {
                return ResponseEntity.status(HttpStatus.OK).body(
                        Map.of("mensagem", ex.getMessage(), "items", List.of())
                );
            }
            throw ex;
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<RotaDTO> buscarRotaPorId(@PathVariable String id) {
        RotaDTO resposta = rotaService.buscarRotaPorId(id);
        return ResponseEntity.ok(resposta);
    }

    @GetMapping("/me/active")
    public ResponseEntity<List<RotaDTO>> buscarMinhasRotasAtivas() {
        List<RotaDTO> resposta = rotaService.buscarMinhasRotasAtivas();
        return ResponseEntity.ok(resposta);
    }

    @GetMapping("/me/history")
    public ResponseEntity<List<RotaDTO>> buscarMinhasRotasPassadas() {
        List<RotaDTO> resposta = rotaService.buscarMinhasRotasPassadas();
        return ResponseEntity.ok(resposta);
    }

    @GetMapping("/me/participating/live")
    public ResponseEntity<List<RotaDTO>> buscarRotasEmQueEstouParticipando() {
        List<RotaDTO> resposta = rotaService.buscarRotasEmQueEstouParticipando();
        return ResponseEntity.ok(resposta);
    }

    @GetMapping("/me/participating")
    public ResponseEntity<List<RotaDTO>> buscarTodasAsRotasQueParticipo() {
        List<RotaDTO> resposta = rotaService.buscarTodasAsRotasQueParticipo();
        return ResponseEntity.ok(resposta);
    }

    //UC24 - Solicitar participação e/ou entrar na rota
    @PostMapping("/{id}/join")
    public ResponseEntity<ParticipacaoRotaDTO> solicitarParticipacao(
            @PathVariable String id,
            @RequestBody(required = false) SolicitarParticipacaoRequest request
    ) {
        if (request == null) {
            request = new SolicitarParticipacaoRequest();
            request.setNotificacoesAtivas(true);
        }
        ParticipacaoRotaDTO resposta = rotaService.solicitarParticipacao(id, request);
        return ResponseEntity.ok(resposta);
    }

    //UC25 - Visualizar progresso da rota (TODO)
    @GetMapping("/{id}/progress")
    public ResponseEntity<Void> visualizarProgressoDaRota(@PathVariable String id) {
        rotaService.visualizarProgressoDaRota();
        return ResponseEntity.ok().build();
    }

    //UC36 - Configurar notificações da rota
    @GetMapping("/{id}/notification-settings")
    public ResponseEntity<ConfiguracaoNotificacaoRotaDTO> obterConfiguracaoNotificacoes(
        @PathVariable String id
    ) {
    ConfiguracaoNotificacaoRotaDTO resposta =
            rotaService.obterConfiguracaoNotificacaoRota(id);

    return ResponseEntity.ok(resposta);
    }

    //UC36 - Configurar notificações da rota
    @PatchMapping("/{id}/notification-settings")
    public ResponseEntity<ConfiguracaoNotificacaoRotaDTO> configurarNotificacoes(
        @PathVariable String id,
        @Valid @RequestBody AtualizarNotificacaoRotaRequest request
    ) {
    ConfiguracaoNotificacaoRotaDTO resposta =
            rotaService.atualizarConfiguracaoNotificacaoRota(id, request);

    return ResponseEntity.ok(resposta);
    }

    //UC26 - Listar participantes da rota (TODO) - feito
    @GetMapping("/{id}/participants")
    public ResponseEntity<ParticipantesRotaResponse> listarParticipantes(@PathVariable String id) {
       ParticipantesRotaResponse resposta = rotaService.listarParticipantes(id);
        return ResponseEntity.ok(resposta);
    }

    //UC26 - Listar solicitações pendentes (TODO) - feito
    @GetMapping("/{id}/requests")
    public ResponseEntity<List<ParticipacaoResumoDTO>> listarSolicitacoesPendentes(@PathVariable String id) {
        List<ParticipacaoResumoDTO> resposta = rotaService.listarSolicitacoesPendentes(id);
        return ResponseEntity.ok(resposta);
    }

    //UC26 - Aprovar solicitação (TODO) - feito
    @PatchMapping("/{id}/requests/{requestId}/approve")
    public ResponseEntity<?> aprovarSolicitacao(
            @PathVariable String id,
            @PathVariable String requestId
    ) {
        try {
            rotaService.aprovarSolicitacao(id, requestId);
            return ResponseEntity.ok(Map.of("mensagem", "Solicitação aprovada com sucesso"));
        } catch (RegraNegocioException ex) {
            return ResponseEntity.badRequest().body(Map.of("mensagem", ex.getMessage()));
        }
    }

    //UC26 - Recusar solicitação (TODO) - feito
    @PatchMapping("/{id}/requests/{requestId}/reject")
    public ResponseEntity<?> recusarSolicitacao(
            @PathVariable String id,
            @PathVariable String requestId
    ) {
        try {
            rotaService.recusarSolicitacao(id, requestId);
            return ResponseEntity.ok(Map.of("mensagem", "Solicitação recusada com sucesso"));
        } catch (RegraNegocioException ex) {
            return ResponseEntity.badRequest().body(Map.of("mensagem", ex.getMessage()));
        }
    }

    //UC26 - Remover participante (TODO)
    @DeleteMapping("/{id}/participants/{participantId}")
    public ResponseEntity<?> removerParticipante(
            @PathVariable String id,
            @PathVariable String participantId
    ) {
        try {
            rotaService.removerParticipante(id, participantId);
            return ResponseEntity.ok(Map.of("mensagem", "Participante removida com sucesso"));
        } catch (RegraNegocioException ex) {
            return ResponseEntity.badRequest().body(Map.of("mensagem", ex.getMessage()));
        }
    }

    //UC26 - Editar rota
    @PatchMapping("/{id}")
    public ResponseEntity<?> editarRota(
            @PathVariable String id,
            @RequestBody @Valid EditarRotaRequest request
    ) {
        try {
            rotaService.editarRota(id, request);
            return ResponseEntity.ok(Map.of("mensagem", "Rota atualizada com sucesso"));
        } catch (RegraNegocioException ex) {
            return ResponseEntity.badRequest().body(Map.of("mensagem", ex.getMessage()));
        }
    }

    //UC28 - Cancelar rota
    @PatchMapping("/{id}/cancel")
    public ResponseEntity<Map<String, String>> cancelarRota(@PathVariable String id) {
        rotaService.cancelarRota(id);
        return ResponseEntity.ok(Map.of("message", "Rota cancelada com sucesso"));
    }

    //Iniciar rota
    @PatchMapping("/{id}/start")
    public ResponseEntity<Map<String, String>> iniciarRota(@PathVariable String id) {
        rotaService.iniciarRota(id);
        return ResponseEntity.ok(Map.of("message", "Rota iniciada com sucesso"));
    }

    //Finalizar rota
    @PatchMapping("/{id}/finish")
    public ResponseEntity<Map<String, String>> finalizarRota(@PathVariable String id) {
        rotaService.finalizarRota(id);
        return ResponseEntity.ok(Map.of("message", "Rota finalizada com sucesso"));
    }

    //UC29 - Filtrar rota (TODO) reutiliza /nearby com query params
    @GetMapping("/filter")
    public ResponseEntity<Void> filtrarRota() {
        rotaService.filtrarRota();
        return ResponseEntity.ok().build();
    }

    //UC30 - Sair da rota (TODO)
    @PostMapping("/{id}/leave")
    public ResponseEntity<Map<String, String>> sairDaRota(@PathVariable String id) {
        rotaService.sairDaRota(id);
        return ResponseEntity.ok(Map.of("mensagem", "Você saiu da rota"));
    }

    //UC31 - Denunciar rota (TODO)
    @PostMapping("/{id}/report")
    public ResponseEntity<Map<String, String>> denunciarRota(
            @PathVariable String id,
            @RequestBody @Valid DenunciarRotaRequest request
    ) {
        rotaService.denunciarRota(id, request);
        return ResponseEntity.ok(Map.of("mensagem", "Denúncia enviada com sucesso"));
    }

    @GetMapping("/{id}/meeting-point")
    public ResponseEntity<br.com.together.dto.PontoEncontroDTO> consultarPontoEncontro(@PathVariable String id) {
        var res = rotaService.consultarPontoEncontro(id);
        return res == null ? ResponseEntity.noContent().build() : ResponseEntity.ok(res);
    }

    @PatchMapping("/{id}/meeting-point")
    public ResponseEntity<?> atualizarPontoEncontro(@PathVariable String id, @RequestBody @jakarta.validation.Valid br.com.together.request.PontoEncontroRequest request) {
        try {
            return ResponseEntity.ok(rotaService.atualizarPontoEncontro(id, request));
        } catch (br.com.together.exception.RegraNegocioException ex) {
            if (ex.getMessage().contains("permissão") || ex.getMessage().contains("Acesso")) {
                return ResponseEntity.status(org.springframework.http.HttpStatus.FORBIDDEN).body(java.util.Map.of("mensagem", ex.getMessage()));
            }
            return ResponseEntity.badRequest().body(java.util.Map.of("mensagem", ex.getMessage()));
        }
    }
}