package br.com.together.service;

import br.com.together.dto.ConexaoDTO;
import br.com.together.dto.SolicitacaoAmizadeDTO;
import br.com.together.dto.UsuariaBuscaDTO;
import br.com.together.dto.response.*;
import br.com.together.exception.RegraNegocioException;
import br.com.together.model.*;
import br.com.together.repository.ConexaoRepository;
import br.com.together.repository.SolicitacaoAmizadeRepository;
import br.com.together.repository.UsuariaRepository;
import br.com.together.request.EnviarSolicitacaoRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;

@Service
public class ConexaoService {

    private static final Logger log = LoggerFactory.getLogger(ConexaoService.class);

    @Autowired private ConexaoRepository conexaoRepository;
    @Autowired private SolicitacaoAmizadeRepository solicitacaoRepository;
    @Autowired private UsuariaRepository usuariaRepository;

    public ListaConexoesResponse listarConexoes() {
        Usuaria usuaria = obterUsuariaLogada();
        log.info("Listando conexões | usuariaId={}", usuaria.getId());

        List<ConexaoDTO> items = conexaoRepository
                .findByUsuariaIdAndStatus(usuaria.getId(), StatusConexao.ATIVA)
                .stream()
                .map(c -> {
                    Usuaria outra = c.getUsuariaA().getId().equals(usuaria.getId())
                            ? c.getUsuariaB()
                            : c.getUsuariaA();

                    return new ConexaoDTO(
                            c.getId(),
                            outra.getId(),
                            outra.getNome(),
                            outra.getFotoPerfil(),
                            null,   //ultimaInteracao — pendente integração com chat
                            null,   //horarioUltimaInteracao — pendente integração com chat
                            0       //mensagensNaoLidas — pendente integração com chat
                    );
                })
                .toList();

        return new ListaConexoesResponse(null, items);
    }

    public BuscaUsuariasResponse buscarUsuarias(String nome) {
        Usuaria usuaria = obterUsuariaLogada();
        String nomeNormalizado = nome == null ? "" : nome.trim();

        log.info("Buscando usuárias | usuariaId={} | nome={}", usuaria.getId(), nomeNormalizado);

        if (nomeNormalizado.isBlank()) {
            return new BuscaUsuariasResponse("Nenhuma usuária encontrada.", List.of());
        }

        List<UsuariaBuscaDTO> items = usuariaRepository
                .buscarPorNomeExcluindoUsuaria(nomeNormalizado, usuaria.getId())
                .stream()
                .map(u -> new UsuariaBuscaDTO(u.getId(), u.getNome(), u.getFotoPerfil()))
                .toList();

        if (items.isEmpty()) {
            return new BuscaUsuariasResponse("Nenhuma usuária encontrada.", List.of());
        }

        return new BuscaUsuariasResponse(null, items);
    }

    public ListaSolicitacoesResponse listarSolicitacoesRecebidas() {
        Usuaria usuaria = obterUsuariaLogada();
        log.info("Listando solicitações recebidas | usuariaId={}", usuaria.getId());

        List<SolicitacaoAmizade> solicitacoes = solicitacaoRepository
                .findByDestinatariaIdAndStatus(usuaria.getId(), StatusSolicitacao.PENDENTE);

        if (solicitacoes.isEmpty()) {
            return new ListaSolicitacoesResponse("Nenhuma solicitação de amizade pendente.", List.of());
        }

        List<SolicitacaoAmizadeDTO> items = solicitacoes.stream()
                .map(s -> new SolicitacaoAmizadeDTO(
                        s.getId(),
                        s.getSolicitante().getId(),
                        s.getSolicitante().getNome(),
                        s.getSolicitante().getFotoPerfil(),
                        s.getCriadaEm()
                ))
                .toList();

        return new ListaSolicitacoesResponse(null, items);
    }

    @Transactional
    public MensagemResponse enviarSolicitacao(EnviarSolicitacaoRequest request) {
        Usuaria usuaria = obterUsuariaLogada();
        String destinatariaId = request.getDestinatariaId();

        if (usuaria.getId().equals(destinatariaId)) {
            log.warn("Tentativa de adicionar a si mesma | usuariaId={}", usuaria.getId());
            throw new RegraNegocioException("Você não pode adicionar a si mesma.");
        }

        Usuaria destinataria = usuariaRepository.findById(destinatariaId)
                .orElseThrow(() -> new RegraNegocioException(
                        "Não foi possível processar a solicitação. Tente novamente."));

        if (conexaoRepository.existsConexaoAtiva(usuaria.getId(), destinatariaId)) {
            log.warn("Já existe conexão ativa | usuariaId={} | destinatariaId={}", usuaria.getId(), destinatariaId);
            throw new RegraNegocioException("Solicitação de amizade já enviada.");
        }

        if (solicitacaoRepository.existsSolicitacaoPendente(usuaria.getId(), destinatariaId)) {
            log.warn("Solicitação duplicada | solicitanteId={} | destinatariaId={}", usuaria.getId(), destinatariaId);
            throw new RegraNegocioException("Solicitação de amizade já enviada.");
        }

        SolicitacaoAmizade solicitacao = new SolicitacaoAmizade();
        solicitacao.setSolicitante(usuaria);
        solicitacao.setDestinataria(destinataria);

        solicitacaoRepository.save(solicitacao);

        log.info("Solicitação enviada | solicitanteId={} | destinatariaId={}", usuaria.getId(), destinatariaId);

        return new MensagemResponse("Solicitação enviada com sucesso");
    }

    @Transactional
    public MensagemResponse aceitarSolicitacao(String requestId) {
        Usuaria usuaria = obterUsuariaLogada();

        SolicitacaoAmizade solicitacao = buscarSolicitacaoComoDestinataria(requestId, usuaria.getId());

        if (solicitacao.getStatus() != StatusSolicitacao.PENDENTE) {
            throw new RegraNegocioException("Apenas solicitações pendentes podem ser aceitas.");
        }

        solicitacao.setStatus(StatusSolicitacao.ACEITA);
        solicitacao.setRespondidaEm(OffsetDateTime.now(ZoneId.of("America/Sao_Paulo")));
        solicitacaoRepository.save(solicitacao);

        Conexao conexao = new Conexao();
        conexao.setUsuariaA(solicitacao.getSolicitante());
        conexao.setUsuariaB(solicitacao.getDestinataria());
        conexaoRepository.save(conexao);

        log.info("Solicitação aceita | requestId={} | conexaoId={} | usuariaId={}", requestId, conexao.getId(), usuaria.getId());

        return new MensagemResponse("Solicitação aceita com sucesso");
    }

    @Transactional
    public MensagemResponse recusarSolicitacao(String requestId) {
        Usuaria usuaria = obterUsuariaLogada();

        SolicitacaoAmizade solicitacao = buscarSolicitacaoComoDestinataria(requestId, usuaria.getId());

        if (solicitacao.getStatus() != StatusSolicitacao.PENDENTE) {
            throw new RegraNegocioException("Apenas solicitações pendentes podem ser recusadas.");
        }

        solicitacao.setStatus(StatusSolicitacao.RECUSADA);
        solicitacao.setRespondidaEm(OffsetDateTime.now(ZoneId.of("America/Sao_Paulo")));
        solicitacaoRepository.save(solicitacao);

        log.info("Solicitação recusada | requestId={} | usuariaId={}", requestId, usuaria.getId());

        return new MensagemResponse("Solicitação recusada");
    }

    @Transactional
    public MensagemResponse removerConexao(String connectionId) {
        Usuaria usuaria = obterUsuariaLogada();

        Conexao conexao = conexaoRepository.findById(connectionId)
                .orElseThrow(() -> new RegraNegocioException(
                        "Não foi possível remover a conexão. Tente novamente."));

        boolean pertenceAUsuaria = conexao.getUsuariaA().getId().equals(usuaria.getId())
                || conexao.getUsuariaB().getId().equals(usuaria.getId());

        if (!pertenceAUsuaria) {
            log.warn("Tentativa inválida de remover conexão | usuariaId={} | connectionId={}", usuaria.getId(), connectionId);
            throw new RegraNegocioException("Não foi possível remover a conexão. Tente novamente.");
        }

        if (conexao.getStatus() != StatusConexao.ATIVA) {
            throw new RegraNegocioException("Não foi possível remover a conexão. Tente novamente.");
        }

        conexao.setStatus(StatusConexao.REMOVIDA);
        conexao.setRemovidaEm(OffsetDateTime.now(ZoneId.of("America/Sao_Paulo")));
        conexaoRepository.save(conexao);

        log.info("Conexão removida | connectionId={} | usuariaId={}", connectionId, usuaria.getId());

        return new MensagemResponse("Conexão removida com sucesso");
    }

    private SolicitacaoAmizade buscarSolicitacaoComoDestinataria(String requestId, String usuariaId) {
        SolicitacaoAmizade solicitacao = solicitacaoRepository.findById(requestId)
                .orElseThrow(() -> new RegraNegocioException(
                        "Não foi possível processar a solicitação. Tente novamente."));

        if (!solicitacao.getDestinataria().getId().equals(usuariaId)) {
            log.warn("Tentativa inválida de manipular solicitação | usuariaId={} | requestId={}", usuariaId, requestId);
            throw new RegraNegocioException("Não foi possível processar a solicitação. Tente novamente.");
        }

        return solicitacao;
    }

    private Usuaria obterUsuariaLogada() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof Usuaria)) {
            throw new RegraNegocioException("Apenas usuárias autenticadas podem gerenciar conexões");
        }
        return (Usuaria) authentication.getPrincipal();
    }
}