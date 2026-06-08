package br.com.together.service.scheduler;

import br.com.together.repository.CadastroPendenteRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;

@Component
public class LimpezaCadastroPendenteScheduler {

    private static final Logger log = LoggerFactory.getLogger(LimpezaCadastroPendenteScheduler.class);

    @Autowired
    private CadastroPendenteRepository cadastroPendenteRepository;

    @Transactional
    @Scheduled(fixedRate = 3_600_000) //60 minutos em ms
    public void limparCadastrosExpirados() {
        LocalDateTime agora = LocalDateTime.now(ZoneId.of("America/Sao_Paulo"));
        log.info("Iniciando limpeza de cadastros pendentes expirados | agora={}", agora);

        cadastroPendenteRepository.deletarExpirados(agora);

        log.info("Limpeza de cadastros pendentes concluída");
    }

}