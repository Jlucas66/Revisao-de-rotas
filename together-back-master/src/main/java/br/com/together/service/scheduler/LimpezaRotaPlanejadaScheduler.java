package br.com.together.service.scheduler;

import br.com.together.model.StatusRotaPlanejada;
import br.com.together.repository.RotaPlanejadaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.time.ZoneId;

@Component
public class LimpezaRotaPlanejadaScheduler {

    private static final Logger log = LoggerFactory.getLogger(LimpezaRotaPlanejadaScheduler.class);

    @Autowired
    private RotaPlanejadaRepository rotaPlanejadaRepository;

    @Transactional
    @Scheduled(fixedRate = 3_600_000) //60 minutos em ms
    public void limparRotasPlanejadas() {
        OffsetDateTime agora = OffsetDateTime.now(ZoneId.of("America/Sao_Paulo"));
        log.info("Iniciando limpeza de rotas planejadas expiradas | agora={}", agora);

        int removidas = rotaPlanejadaRepository.deletarExpiradas(agora);

        log.info("Limpeza de rotas planejadas concluída | removidas={}", removidas);
    }
}