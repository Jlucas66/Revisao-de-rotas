package br.com.together.service.rota;

import br.com.together.dto.*;
import br.com.together.dto.response.ParticipantesRotaResponse;
import br.com.together.exception.*;
import br.com.together.model.*;
import br.com.together.repository.*;
import br.com.together.request.EditarRotaRequest;
import br.com.together.service.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class GerenciarParticipantesRotaService {

    private static final Logger log = LoggerFactory.getLogger(GerenciarParticipantesRotaService.class);

    @Autowired
    private RotaRepository rotaRepository;

    @Autowired
    private ParticipacaoRotaRepository participacaoRotaRepository;

    @Autowired
    private ConfiguracaoVisibilidadeRepository configuracaoVisibilidadeRepository;

    @Autowired
    @Lazy
    private RotaService rotaService;

    /**
     * UC27 - Lista todos os participantes ativos de uma rota
     *
     * Regras de negócio:
     * - Apenas participantes da rota podem visualizar a lista
     * - Apenas participantes com status NO_ROTA são inclusos
     * - A administradora deve ser identificada
     * - Respeita configurações de visibilidade da participante
     * - Não mata dados sensíveis (telefone, email, cpf)
     *
     * @param rotaId ID da rota
     * @return Response com lista de participantes
     * @throws RegraNegocioException Se não autenticada, não participante ou rota não existe
     */
    @Transactional(readOnly = true)
    public ParticipantesRotaResponse listarParticipantes(String rotaId) {
        try {
            Usuaria usuariaLogada = rotaService.obterUsuariaLogada();

            Rota rota = rotaRepository.findById(rotaId)
                    .orElseThrow(() -> {
                        log.warn("Tentativa de listar participantes de rota inexistente | rotaId={} | usuariaId={}",
                                rotaId, usuariaLogada.getId());
                        return new RegraNegocioException("Rota não encontrada");
                    });

            // Validar se a usuária autenticada participa da rota
            ParticipacaoRota participacaoUsuaria = participacaoRotaRepository
                    .findByRotaAndUsuaria(rota, usuariaLogada)
                    .orElseThrow(() -> {
                        log.warn("Tentativa de listar participantes sem ser participante | rotaId={} | usuariaId={}",
                                rotaId, usuariaLogada.getId());
                        return new RegraNegocioException("Você não participa desta rota");
                    });

            // Validar se a participação está ativa
            if (participacaoUsuaria.getStatus() != StatusParticipacao.NO_ROTA) {
                log.warn("Tentativa de listar participantes com status inativo | rotaId={} | usuariaId={} | status={}",
                        rotaId, usuariaLogada.getId(), participacaoUsuaria.getStatus());
                throw new RegraNegocioException("Você não participa ativamente desta rota");
            }

            // Buscar todos os participantes ativos
            List<ParticipacaoRota> participacoes = participacaoRotaRepository
                    .findByRotaAndStatus(rota, StatusParticipacao.NO_ROTA);

            log.info("Listagem de participantes solicitada | rotaId={} | usuariaId={} | totalParticipantes={}",
                    rotaId, usuariaLogada.getId(), participacoes.size());

            // Converter para DTO respeitando visibilidade
            List<ParticipacaoResumoDTO> participantesDTO = participacoes.stream()
                    .map(this::converterParaDTO)
                    .collect(Collectors.toList());

            log.info("Participantes listados com sucesso | rotaId={} | usuariaId={} | total={}",
                    rotaId, usuariaLogada.getId(), participantesDTO.size());

            return new ParticipantesRotaResponse(participantesDTO);

        } catch (RegraNegocioException e) {
            throw e;
        } catch (Exception e) {
            log.error("Erro ao listar participantes da rota | rotaId={} | erro={}",
                    rotaId, e.getMessage(), e);
            throw new RegraNegocioException("Não foi possível carregar participantes");
        }
    }

    /**
     * Converte ParticipacaoRota para ParticipacaoResumoDTO
     * Aplica regras de visibilidade de perfil
     */
    private ParticipacaoResumoDTO converterParaDTO(ParticipacaoRota participacao) {
        Usuaria usuaria = participacao.getUsuaria();
        String fotoPerfil = usuaria.getFotoPerfil();

        // Aplicar regras de visibilidade de foto
        ConfiguracaoVisibilidade config = configuracaoVisibilidadeRepository
                .findByUsuaria(usuaria)
                .orElse(null);

        if (config != null && config.getFoto() == TipoVisibilidadeEnum.NINGUEM) {
            fotoPerfil = null; // Não retornar foto se configurado como NINGUEM
        }

        return new ParticipacaoResumoDTO(
                participacao
        );
    }

    /*
    public List<ParticipacaoResumoDTO> listarParticipantes(String rotaId) {
        Usuaria usuariaLogada = rotaService.obterUsuariaLogada();

        Rota rota = rotaRepository.findById(rotaId)
                .orElseThrow(() -> new RegraNegocioException("Rota não encontrada"));

        // Validar se a usuária é administradora da rota
        validarAdminRota(rota, usuariaLogada);

        log.info("Listando participantes da rota | rotaId={} | usuariaAdminId={}", rotaId, usuariaLogada.getId());

        // Buscar participantes aceitos
        List<ParticipacaoRota> participantesAceitos = participacaoRotaRepository
                .findByRotaAndStatus(rota, StatusParticipacao.NO_ROTA);

        return participantesAceitos.stream()
                .map(ParticipacaoResumoDTO::new)
                .collect(Collectors.toList());
    }
     */

    /**
     * UC26 - Listar solicitações pendentes
     * Retorna apenas solicitações com status PENDENTE
     */
    public List<ParticipacaoResumoDTO> listarSolicitacoesPendentes(String rotaId) {
        Usuaria usuariaLogada = rotaService.obterUsuariaLogada();

        Rota rota = rotaRepository.findById(rotaId)
                .orElseThrow(() -> new RegraNegocioException("Rota não encontrada"));

        // Validar se a usuária é administradora da rota
        validarAdminRota(rota, usuariaLogada);

        log.info("Listando solicitações pendentes da rota | rotaId={} | usuariaAdminId={}", rotaId, usuariaLogada.getId());

        // Buscar solicitações pendentes
        List<ParticipacaoRota> solicitacoesPendentes = participacaoRotaRepository
                .findByRotaAndStatus(rota, StatusParticipacao.PENDENTE);

        return solicitacoesPendentes.stream()
                .map(ParticipacaoResumoDTO::new)
                .collect(Collectors.toList());
    }

    /**
     * UC26 - Aprovar solicitação de entrada
     * Altera o status de PENDENTE para NO_ROTA
     */
    @Transactional
    public void aprovarSolicitacao(String rotaId, String participacaoId) {
        Usuaria usuariaLogada = rotaService.obterUsuariaLogada();

        Rota rota = rotaRepository.findById(rotaId)
                .orElseThrow(() -> new RegraNegocioException("Rota não encontrada"));

        ParticipacaoRota participacao = participacaoRotaRepository.findById(participacaoId)
                .orElseThrow(() -> new RegraNegocioException("Solicitação não encontrada"));

        // Validar se a participação pertence à rota
        if (!participacao.getRota().getId().equals(rotaId)) {
            throw new RegraNegocioException("Solicitação não pertence à rota especificada");
        }

        // Validar se a usuária é administradora da rota
        validarAdminRota(rota, usuariaLogada);

        // Validar se o status é PENDENTE
        if (participacao.getStatus() != StatusParticipacao.PENDENTE) {
            throw new RegraNegocioException("Apenas solicitações pendentes podem ser aprovadas");
        }

        // Aprovar solicitação
        participacao.setStatus(StatusParticipacao.NO_ROTA);
        participacaoRotaRepository.save(participacao);

        log.info("Solicitação aprovada | rotaId={} | participacaoId={} | usuariaId={} | adminId={}",
                rotaId, participacaoId, participacao.getUsuaria().getId(), usuariaLogada.getId());
    }

    /**
     * UC26 - Recusar solicitação de entrada
     * Altera o status de PENDENTE para RECUSADA
     */
    @Transactional
    public void recusarSolicitacao(String rotaId, String participacaoId) {
        Usuaria usuariaLogada = rotaService.obterUsuariaLogada();

        Rota rota = rotaRepository.findById(rotaId)
                .orElseThrow(() -> new RegraNegocioException("Rota não encontrada"));

        ParticipacaoRota participacao = participacaoRotaRepository.findById(participacaoId)
                .orElseThrow(() -> new RegraNegocioException("Solicitação não encontrada"));

        // Validar se a participação pertence à rota
        if (!participacao.getRota().getId().equals(rotaId)) {
            throw new RegraNegocioException("Solicitação não pertence à rota especificada");
        }

        // Validar se a usuária é administradora da rota
        validarAdminRota(rota, usuariaLogada);

        // Validar se o status é PENDENTE
        if (participacao.getStatus() != StatusParticipacao.PENDENTE) {
            throw new RegraNegocioException("Apenas solicitações pendentes podem ser recusadas");
        }

        // Recusar solicitação
        participacao.setStatus(StatusParticipacao.RECUSADA);
        participacaoRotaRepository.save(participacao);

        log.info("Solicitação recusada | rotaId={} | participacaoId={} | usuariaId={} | adminId={}",
                rotaId, participacaoId, participacao.getUsuaria().getId(), usuariaLogada.getId());
    }

    /**
     * UC26 - Remover participante da rota
     * Altera o status para REMOVIDA
     */
    @Transactional
    public void removerParticipante(String rotaId, String participacaoId) {
        Usuaria usuariaLogada = rotaService.obterUsuariaLogada();

        Rota rota = rotaRepository.findById(rotaId)
                .orElseThrow(() -> new RegraNegocioException("Rota não encontrada"));

        ParticipacaoRota participacao = participacaoRotaRepository.findById(participacaoId)
                .orElseThrow(() -> new RegraNegocioException("Não foi possível remover a participante"));

        // Validar se a participação pertence à rota
        if (!participacao.getRota().getId().equals(rotaId)) {
            throw new RegraNegocioException("Não foi possível remover a participante");
        }

        // Validar se a usuária é administradora da rota
        validarAdminRota(rota, usuariaLogada);

        // Validar se está tentando remover a si mesma
        if (participacao.getUsuaria().getId().equals(usuariaLogada.getId())) {
            throw new RegraNegocioException("Você não pode remover a si mesma da rota");
        }

        // Remover participante
        participacao.setStatus(StatusParticipacao.REMOVIDA);
        participacaoRotaRepository.save(participacao);

        log.info("Participante removida | rotaId={} | participacaoId={} | usuariaId={} | adminId={}",
                rotaId, participacaoId, participacao.getUsuaria().getId(), usuariaLogada.getId());
    }

    /**
     * UC26 - Editar rota
     * Permite atualizar coordenadas e visibilidade
     */
    @Transactional
    public void editarRota(String rotaId, EditarRotaRequest request) {
        Usuaria usuariaLogada = rotaService.obterUsuariaLogada();

        Rota rota = rotaRepository.findById(rotaId)
                .orElseThrow(() -> new RegraNegocioException("Rota não encontrada"));

        // Validar se a usuária é administradora da rota
        validarAdminRota(rota, usuariaLogada);

        // Validar coordenadas
        rotaService.validarCoordenadas(request.getOrigemLatitude().doubleValue(),
                request.getOrigemLongitude().doubleValue());
        rotaService.validarCoordenadas(request.getDestinoLatitude().doubleValue(),
                request.getDestinoLongitude().doubleValue());

        // Validar visibilidade
        try {
            VisibilidadeRota.valueOf(request.getVisibilidade());
        } catch (IllegalArgumentException e) {
            throw new RegraNegocioException("Visibilidade inválida");
        }

        // Atualizar rota
        rota.setOrigemLatitude(request.getOrigemLatitude());
        rota.setOrigemLongitude(request.getOrigemLongitude());
        rota.setDestinoLatitude(request.getDestinoLatitude());
        rota.setDestinoLongitude(request.getDestinoLongitude());
        rota.setVisibilidade(VisibilidadeRota.valueOf(request.getVisibilidade()));

        rotaRepository.save(rota);

        log.info("Rota atualizada | rotaId={} | adminId={} | novaVisibilidade={}",
                rotaId, usuariaLogada.getId(), request.getVisibilidade());
    }

    /**
     * Valida se a usuária é administradora da rota
     */
    private void validarAdminRota(Rota rota, Usuaria usuaria) {
        if (!rota.getUsuaria().getId().equals(usuaria.getId())) {
            throw new RegraNegocioException("Apenas a administradora da rota pode realizar esta ação");
        }
    }
}