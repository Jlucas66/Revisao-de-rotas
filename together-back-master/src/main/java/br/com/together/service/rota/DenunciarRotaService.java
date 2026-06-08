package br.com.together.service.rota;

import br.com.together.dto.*;
import br.com.together.exception.*;
import br.com.together.model.*;
import br.com.together.repository.*;
import br.com.together.request.*;
import br.com.together.service.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DenunciarRotaService {

    private static final Logger log = LoggerFactory.getLogger(DenunciarRotaService.class);

    @Autowired
    private RotaRepository rotaRepository;

    @Autowired
    private ParticipacaoRotaRepository participacaoRotaRepository;

    @Autowired
    private DenunciaRepository denunciaRepository;

    @Autowired
    @Lazy
    private RotaService rotaService;

    public void denunciarRota(String rotaId, DenunciarRotaRequest request) {
        throw new RegraNegocioException("TODO - Funcionalidade em desenvolvimento.");
    }
}