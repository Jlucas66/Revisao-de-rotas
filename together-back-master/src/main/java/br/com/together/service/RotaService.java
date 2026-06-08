package br.com.together.service;

import br.com.together.dto.*;
import br.com.together.dto.response.ParticipantesRotaResponse;
import br.com.together.dto.ParticipacaoResumoDTO;
import br.com.together.dto.ParticipacaoRotaDTO;
import br.com.together.dto.ConfiguracaoNotificacaoRotaDTO;
import br.com.together.dto.PaginacaoDTO;
import br.com.together.dto.RotaCriadaDTO;
import br.com.together.dto.RotaDTO;
import br.com.together.dto.RotaProximaDTO;
import br.com.together.dto.response.RotasProximasResponse;
import br.com.together.exception.RegraNegocioException;
import br.com.together.model.Usuaria;
import br.com.together.request.AtualizarNotificacaoRotaRequest;
import br.com.together.request.CriarRotaRequest;
import br.com.together.request.DenunciarRotaRequest;
import br.com.together.request.EditarRotaRequest;
import br.com.together.request.RotasProximasRequest;
import br.com.together.request.SolicitarParticipacaoRequest;
import br.com.together.service.rota.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class RotaService {

    private static final Logger log = LoggerFactory.getLogger(RotaService.class);
    private static final double VELOCIDADE_MEDIA_KMH = 5.0; //é para ser caminhada

    //Fachada
    @Autowired private CriarRotaService criarRotaService;
    @Autowired private CancelarRotaService cancelarRotaService;
    @Autowired private ParticipacaoRotaService participacaoRotaService;
    @Autowired private ConsultaRotaService consultaRotaService;
    @Autowired private GerenciarParticipantesRotaService gerenciarParticipantesRotaService;
    @Autowired private SairDaRotaService sairDaRotaService;
    @Autowired private DenunciarRotaService denunciarRotaService;
    @Autowired private VisualizarRotasProximasService visualizarRotasProximasService;
    @Autowired private br.com.together.service.rota.GerenciarPontoEncontroService gerenciarPontoEncontroService;
    @Autowired private br.com.together.service.rota.ResponderConviteService responderConviteService;

    public br.com.together.dto.PontoEncontroDTO consultarPontoEncontro(String rotaId) {
        return gerenciarPontoEncontroService.consultarPontoEncontro(rotaId);
    }
    public java.util.Map<String, Object> atualizarPontoEncontro(String rotaId, br.com.together.request.PontoEncontroRequest request) {
        return gerenciarPontoEncontroService.atualizarPontoEncontro(rotaId, request);
    }
    @Autowired private ConfiguracaoNotificacaoRotaService configuracaoNotificacaoRotaService;

    public RotaCriadaDTO criarRota(CriarRotaRequest request) {
        return criarRotaService.criarRota(request);
    }

    public PaginacaoDTO<RotaProximaDTO> visualizarRotasProximasDisponiveis(RotasProximasRequest request) {
        return visualizarRotasProximasService.buscarRotasProximas(request);
    }

    public ParticipacaoRotaDTO solicitarParticipacao(String rotaId, SolicitarParticipacaoRequest request) {
        return participacaoRotaService.solicitarParticipacao(rotaId, request);
    }

    public void cancelarRota(String rotaId) {
        cancelarRotaService.cancelarRota(rotaId);
    }

    public void iniciarRota(String rotaId) {
        cancelarRotaService.iniciarRota(rotaId);
    }

    public void finalizarRota(String rotaId) {
        cancelarRotaService.finalizarRota(rotaId);
    }

    public RotaDTO buscarRotaPorId(String rotaId) {
        return consultaRotaService.buscarRotaPorId(rotaId);
    }

    public List<RotaDTO> buscarMinhasRotasAtivas() {
        return consultaRotaService.buscarMinhasRotasAtivas();
    }

    public List<RotaDTO> buscarMinhasRotasPassadas() {
        return consultaRotaService.buscarMinhasRotasPassadas();
    }

    public List<RotaDTO> buscarRotasEmQueEstouParticipando() {
        return consultaRotaService.buscarRotasEmQueEstouParticipando();
    }

    public List<RotaDTO> buscarTodasAsRotasQueParticipo() {
        return consultaRotaService.buscarTodasAsRotasQueParticipo();
    }

    public ParticipantesRotaResponse listarParticipantes(String rotaId) {
        //TODO: UC26 - Listar participantes
        return gerenciarParticipantesRotaService.listarParticipantes(rotaId);
    }

    public List<ParticipacaoResumoDTO> listarSolicitacoesPendentes(String rotaId) {
        //TODO: UC26 - Listar solicitações pendentes
        return gerenciarParticipantesRotaService.listarSolicitacoesPendentes(rotaId);
    }

    public void aprovarSolicitacao(String rotaId, String requestId) {
        //TODO: UC26 - Aprovar solicitação
        gerenciarParticipantesRotaService.aprovarSolicitacao(rotaId, requestId);
    }

    public void recusarSolicitacao(String rotaId, String requestId) {
        //TODO: UC26 - Recusar solicitação
        gerenciarParticipantesRotaService.recusarSolicitacao(rotaId, requestId);
    }

    public void removerParticipante(String rotaId, String participanteId) {
        //TODO: UC26 - Remover participante
        gerenciarParticipantesRotaService.removerParticipante(rotaId, participanteId);
    }

    public void editarRota(String rotaId, EditarRotaRequest request) {
        //UC26 - Editar rota
        gerenciarParticipantesRotaService.editarRota(rotaId, request);
    }

    public Map<String, String> sairDaRota(String rotaId) {
        return sairDaRotaService.sairDaRota(rotaId);
    }

    public void denunciarRota(String rotaId, DenunciarRotaRequest request) {
        //TODO: UC31 - Denunciar rota
        denunciarRotaService.denunciarRota(rotaId, request);
    }

    public void visualizarProgressoDaRota() {
        //TODO: acompanhamento em tempo real da rota
        throw new RegraNegocioException("Funcionalidade em desenvolvimento");
    }

    public void gerenciarParticipantesDaRota() {
        //TODO: aprovar/recusar/remover participantes
        throw new RegraNegocioException("Funcionalidade em desenvolvimento");
    }

    public void visualizarParticipantesDaRota() {
        //TODO: listar participantes respeitando privacidade
        throw new RegraNegocioException("Funcionalidade em desenvolvimento");
    }

    public void filtrarRota() {
        //TODO: filtros avançados por distância, horário, visibilidade
        throw new RegraNegocioException("Funcionalidade em desenvolvimento");
    }

    public br.com.together.dto.ConviteDetalheDTO consultarConvite(String inviteId) {
        return responderConviteService.consultarConvite(inviteId);
    }

    public Map<String, Object> aceitarConvite(String inviteId) {
        return responderConviteService.aceitarConvite(inviteId);
    }

    public Map<String, Object> recusarConvite(String inviteId) {
        return responderConviteService.recusarConvite(inviteId);
    }

    //Funções em comum

    public Usuaria obterUsuariaLogada() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof Usuaria)) {
            throw new RegraNegocioException("Apenas usuárias autenticadas podem realizar esta ação");
        }
        return (Usuaria) authentication.getPrincipal();
    }

    public ConfiguracaoNotificacaoRotaDTO obterConfiguracaoNotificacaoRota(
            String rotaId
    ) {
        return configuracaoNotificacaoRotaService.obterConfiguracao(rotaId);
    }

    public ConfiguracaoNotificacaoRotaDTO atualizarConfiguracaoNotificacaoRota(
            String rotaId,
            AtualizarNotificacaoRotaRequest request
    ) {
        return configuracaoNotificacaoRotaService
                .atualizarConfiguracao(rotaId, request);
    }
    public void validarCoordenadas(double latitude, double longitude) {
        if (latitude < -90 || latitude > 90) {
            throw new RegraNegocioException("Latitude inválida");
        }
        if (longitude < -180 || longitude > 180) {
            throw new RegraNegocioException("Longitude inválida");
        }
    }

    public void validarPontoEncontro(double origemLat, double origemLon,
                                     double destinoLat, double destinoLon,
                                     double pontoLat, double pontoLon) {
        double distanciaOrigemAtePonto = calcularDistanciaKm(origemLat, origemLon, pontoLat, pontoLon);
        double distanciaPontoAteDestino = calcularDistanciaKm(pontoLat, pontoLon, destinoLat, destinoLon);
        double distanciaTotal = calcularDistanciaKm(origemLat, origemLon, destinoLat, destinoLon);

        if ((distanciaOrigemAtePonto + distanciaPontoAteDestino) > distanciaTotal + 0.5) {
            throw new RegraNegocioException("O ponto de encontro deve pertencer ao trajeto da rota");
        }
    }

    public double calcularDistanciaKm(double lat1, double lon1, double lat2, double lon2) {
        final double RAIO_TERRA_KM = 6371.0;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1))
                * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2)
                * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return Math.round((RAIO_TERRA_KM * c) * 10.0) / 10.0;
    }

    public int calcularTempoEstimadoMinutos(double distanciaKm) {
        double tempoHoras = distanciaKm / VELOCIDADE_MEDIA_KMH;
        return Math.max(1, (int) Math.ceil(tempoHoras * 60));
    }
}