package br.com.together.service.rota;

import br.com.together.dto.ConfiguracaoNotificacaoRotaDTO;
import br.com.together.exception.RegraNegocioException;
import br.com.together.model.ParticipacaoRota;
import br.com.together.model.Rota;
import br.com.together.model.Usuaria;
import br.com.together.repository.ParticipacaoRotaRepository;
import br.com.together.repository.RotaRepository;
import br.com.together.request.AtualizarNotificacaoRotaRequest;
import br.com.together.service.RotaService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class ConfiguracaoNotificacaoRotaService {

    @Autowired
    private RotaRepository rotaRepository;

    @Autowired
    private ParticipacaoRotaRepository participacaoRotaRepository;

    @Autowired
    @Lazy
    private RotaService rotaService;

    @Transactional(readOnly = true)
    public ConfiguracaoNotificacaoRotaDTO obterConfiguracao(String rotaId) {

        Usuaria usuaria = rotaService.obterUsuariaLogada();

        Rota rota = rotaRepository.findById(rotaId)
                .orElseThrow(() ->
                        new RegraNegocioException("Rota não encontrada"));

        ParticipacaoRota participacao = participacaoRotaRepository
                .findByRotaAndUsuaria(rota, usuaria)
                .orElseThrow(() ->
                        new RegraNegocioException(
                                "Você não participa desta rota"));

        return new ConfiguracaoNotificacaoRotaDTO(
                participacao.getNotificacoesAtivas()
        );
    }

    @Transactional
    public ConfiguracaoNotificacaoRotaDTO atualizarConfiguracao(
            String rotaId,
            AtualizarNotificacaoRotaRequest request
    ) {

        Usuaria usuaria = rotaService.obterUsuariaLogada();

        Rota rota = rotaRepository.findById(rotaId)
                .orElseThrow(() ->
                        new RegraNegocioException("Rota não encontrada"));

        ParticipacaoRota participacao = participacaoRotaRepository
                .findByRotaAndUsuaria(rota, usuaria)
                .orElseThrow(() ->
                        new RegraNegocioException(
                                "Você não participa desta rota"));

        participacao.setNotificacoesAtivas(
                request.notificacoesAtivas()
        );

        participacaoRotaRepository.save(participacao);

        log.info(
                "Configuração de notificações alterada | rotaId={} | usuariaId={} | ativo={}",
                rotaId,
                usuaria.getId(),
                request.notificacoesAtivas()
        );

        return new ConfiguracaoNotificacaoRotaDTO(
                participacao.getNotificacoesAtivas()
        );
    }
}