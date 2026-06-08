package br.com.together.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class NotificacaoService {
    private static final Logger log = LoggerFactory.getLogger(NotificacaoService.class);

    public void enviarNotificacao(String usuariaId, String titulo, String mensagem) {
        log.info("[PUSH NOTIFICATION] Enviando para {}: {} - {}", usuariaId, titulo, mensagem);
    }
}