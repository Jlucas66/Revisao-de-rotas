package br.com.together.service;

import br.com.together.exception.*;
import br.com.together.model.*;
import br.com.together.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

@Service
public class TokenConfirmacaoService {

    @Autowired
    private TokenConfirmacaoRepository repository;

    private static final int MAXIMO_TENTATIVAS = 5;

    private static final ZoneId FUSO_BRASILIA = ZoneId.of("America/Sao_Paulo");

    public TokenConfirmacaoService(TokenConfirmacaoRepository repository) {
        this.repository = repository;
    }

    public TokenConfirmacao buscarPorToken(String token) {
        return repository.findByToken(token).orElse(null);
    }

    private void salvarToken(Usuaria usuaria, String valor, TipoToken tipo, int minutos) {
        LocalDateTime agora = LocalDateTime.now(FUSO_BRASILIA);

        TokenConfirmacao t = new TokenConfirmacao();
        t.setToken(valor);
        t.setUsuaria(usuaria);
        t.setTipo(tipo);
        t.setCriadoEm(agora);
        t.setExpiracao(agora.plusMinutes(minutos));
        repository.save(t);
    }

    public String gerarTokenAtivacao(Usuaria usuaria) {
        validarReenvio(usuaria);
        String token = java.util.UUID.randomUUID().toString();

        salvarToken(usuaria, token, TipoToken.ATIVACAO, 10);
        return token;
    }

    public String gerarCodigoRecuperacao(Usuaria usuaria) {
        validarReenvio(usuaria);
        repository.deleteByUsuariaAndTipo(usuaria, TipoToken.RECUPERACAO_SENHA);

        String codigo = String.format("%05d", new Random().nextInt(100000));
        salvarToken(usuaria, codigo, TipoToken.RECUPERACAO_SENHA, 10);
        return codigo;
    }

    public TokenConfirmacao buscarEValidarToken(String token, String email, TipoToken tipo) {
        TokenConfirmacao t = repository.findByToken(token)
                .orElseThrow(() -> new RegraNegocioException("Código inválido."));

        if (!t.getUsuaria().getEmail().equals(email)) {
            throw new RegraNegocioException("Código inválido.");
        }
        if (t.getTipo() != tipo) {
            throw new RegraNegocioException("Operação inválida.");
        }
        if (t.getExpiracao().isBefore(LocalDateTime.now(FUSO_BRASILIA))) {
            throw new RegraNegocioException("O código expirou. Solicite um novo.");
        }

        return t;
    }

    public void deletar(TokenConfirmacao token) {
        repository.delete(token);
    }

    public void deletarPorMulher(Usuaria usuaria) {
        repository.deleteByUsuaria(usuaria);
    }

    public void validarReenvio(Usuaria usuaria) {
        List<TokenConfirmacao> tokens = repository.findByUsuaria(usuaria);
        LocalDateTime agora = LocalDateTime.now(FUSO_BRASILIA);

        // Validar tempo mínimo entre reenvios (2 minutos)
        tokens.stream()
                .max(Comparator.comparing(TokenConfirmacao::getCriadoEm))
                .ifPresent(ultimo -> {
                    if (ultimo.getCriadoEm().plusMinutes(2).isAfter(agora)) {
                        throw new RegraNegocioException("Aguarde 2 minutos antes de solicitar novo código.");
                    }
                });

        // Validar limite diário de reenvios (máximo 5 por dia)
        long hoje = tokens.stream()
                .filter(t -> t.getCriadoEm().toLocalDate().equals(agora.toLocalDate()))
                .count();

        if (hoje >= 5) {
            throw new RegraNegocioException("Limite de 5 reenvios por dia atingido. Tente novamente amanhã.");
        }
    }
}