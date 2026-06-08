package br.com.together.service;

import br.com.together.exception.RegraNegocioException;
import br.com.together.model.TokenBlacklist;
import br.com.together.repository.TokenBlacklistRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

@Service
public class LogoutService {

    private static final Logger logger = LoggerFactory.getLogger(LogoutService.class);

    @Autowired
    private TokenBlacklistRepository tokenBlacklistRepository;

    @Autowired
    private TokenLoginService tokenLoginService;

    @Transactional
    public void realizarLogout(String tokenFormatado) {
        try {
            if (tokenFormatado == null || !tokenFormatado.startsWith("Bearer ")) {
                logger.warn("Tentativa de logout com token em formato inválido");
                throw new RegraNegocioException("Token invalido.");
            }

            String token = tokenFormatado.replace("Bearer ", "");

            if (tokenBlacklistRepository.existsByToken(token)) {
                logger.info("Token já estava na blacklist - operação idempotente realizada com sucesso");
                return; // Idempotência
            }

            Date expirationDate = tokenLoginService.extrairDataExpiracao(token);
            if (expirationDate == null) {
                logger.warn("Falha ao extrair data de expiração do token durante logout");
                throw new RegraNegocioException("Nao foi possivel encerrar a sessao.");
            }

            LocalDateTime dataExpiracao = expirationDate.toInstant()
                    .atZone(ZoneId.systemDefault())
                    .toLocalDateTime();

            tokenBlacklistRepository.save(new TokenBlacklist(null, token, dataExpiracao));
            logger.info("Logout realizado com sucesso - token adicionado à blacklist");
        } catch (RegraNegocioException e) {
            logger.error("Erro ao realizar logout: {}", e.getMessage());
            throw e;
        }
    }

    public boolean isTokenInvalido(String token) {
        return tokenBlacklistRepository.existsByToken(token);
    }

    @Scheduled(cron = "0 0 3 * * ?")
    @Transactional
    public void limparBlacklist() {
        tokenBlacklistRepository.deletarTokensExpirados(LocalDateTime.now());
    }
}