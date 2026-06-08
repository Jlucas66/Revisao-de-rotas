package br.com.together.service.scheduler;

import br.com.together.model.ConviteRota;
import br.com.together.model.StatusConvite;
import br.com.together.repository.ConviteRotaRepository;
import br.com.together.service.NotificacaoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;

@Component
public class LimpezaConvitesExpiradosScheduler {

    @Autowired private ConviteRotaRepository conviteRotaRepository;
    @Autowired private NotificacaoService notificacaoService;

    @Scheduled(cron = "0 0 * * * *") // Roda de hora em hora
    @Transactional
    public void expirarConvitesPassados() {
        OffsetDateTime agora = OffsetDateTime.now(ZoneId.of("America/Sao_Paulo"));
        List<ConviteRota> expirados = conviteRotaRepository.findByStatusAndExpiraEmBefore(StatusConvite.PENDENTE, agora);

        for (ConviteRota convite : expirados) {
            convite.setStatus(StatusConvite.EXPIRADO);
            notificacaoService.enviarNotificacao(convite.getRota().getUsuaria().getId(), "Convite Expirado", "O convite de " + convite.getConvidada().getNome() + " expirou.");
        }
        
        if (!expirados.isEmpty()) {
            conviteRotaRepository.saveAll(expirados);
        }
    }
}