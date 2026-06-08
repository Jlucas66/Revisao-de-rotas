package br.com.together.service.rota;

import br.com.together.client.NominatimClient;
import br.com.together.dto.*;
import br.com.together.exception.*;
import br.com.together.model.*;
import br.com.together.repository.*;
import br.com.together.request.*;
import br.com.together.service.*;
import br.com.together.service.RotaService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CriarRotaService {

    private static final Logger log = LoggerFactory.getLogger(CriarRotaService.class);

    @Autowired
    private RotaRepository rotaRepository;

    @Autowired
    private ParticipacaoRotaRepository participacaoRotaRepository;

    @Autowired
    private NominatimClient nominatimClient;

    @Autowired
    @Lazy
    private RotaService rotaService;

    @Autowired
    private EnderecoRecenteService enderecoRecenteService;

    @Transactional
    public RotaCriadaDTO criarRota(CriarRotaRequest request) {
        try {
            Usuaria usuariaLogada = rotaService.obterUsuariaLogada();
            PontoEncontroRequest peReq = request.getPontoEncontro();
            java.math.BigDecimal peLat, peLon;
            String peNome;

            if (Boolean.TRUE.equals(peReq.getIgualAoInicioDaRota())) {
                peLat = request.getOrigemLatitude();
                peLon = request.getOrigemLongitude();
                peNome = request.getNomeOrigem();
            } else {
                if (peReq.getLatitude() == null || peReq.getLongitude() == null || peReq.getNomeLocal() == null || peReq.getNomeLocal().isBlank()) {
                    throw new RegraNegocioException("Dados do ponto de encontro ausentes");
                }
                peLat = peReq.getLatitude();
                peLon = peReq.getLongitude();
                peNome = peReq.getNomeLocal().replaceAll("<[^>]*>", "").trim();
            }

            rotaService.validarCoordenadas(request.getOrigemLatitude().doubleValue(), request.getOrigemLongitude().doubleValue());
            rotaService.validarCoordenadas(request.getDestinoLatitude().doubleValue(), request.getDestinoLongitude().doubleValue());
            rotaService.validarCoordenadas(peLat.doubleValue(), peLon.doubleValue());

            rotaService.validarPontoEncontro(request.getOrigemLatitude().doubleValue(), request.getOrigemLongitude().doubleValue(),
                    request.getDestinoLatitude().doubleValue(), request.getDestinoLongitude().doubleValue(), peLat.doubleValue(), peLon.doubleValue());

            double distanciaKm = rotaService.calcularDistanciaKm(request.getOrigemLatitude().doubleValue(), request.getOrigemLongitude().doubleValue(),
                    request.getDestinoLatitude().doubleValue(), request.getDestinoLongitude().doubleValue());
            int tempoMinutos = rotaService.calcularTempoEstimadoMinutos(distanciaKm);

            br.com.together.client.NominatimClient.NominatimResponse geocode = nominatimClient.reverseGeocode(peLat.doubleValue(), peLon.doubleValue());
            Endereco endereco = montarEnderecoDeGeocode(geocode);

            PontoEncontro pontoEncontro = new PontoEncontro();

            if (peReq.getLatitude() != null && peReq.getLongitude() != null) {
                boolean igualAoInicio = peReq.getLatitude().compareTo(request.getOrigemLatitude()) == 0
                        && peReq.getLongitude().compareTo(request.getOrigemLongitude()) == 0;
                peReq.setIgualAoInicioDaRota(igualAoInicio);
            } else {
                peReq.setIgualAoInicioDaRota(true);
            }
            pontoEncontro.setNomeLocal(peNome);
            pontoEncontro.setLatitude(peLat);
            pontoEncontro.setLongitude(peLon);
            pontoEncontro.setEndereco(endereco);

            Rota rota = new Rota();
            rota.setNome(request.getNome());
            rota.setOrigemLatitude(request.getOrigemLatitude());
            rota.setOrigemLongitude(request.getOrigemLongitude());
            rota.setDestinoLatitude(request.getDestinoLatitude());
            rota.setDestinoLongitude(request.getDestinoLongitude());
            rota.setNomeOrigem(request.getNomeOrigem());
            rota.setNomeDestino(request.getNomeDestino());
            rota.setHorarioPartida(request.getHorarioPartida());
            rota.setTempoEstimado(tempoMinutos);
            rota.setDistanciaEstimada(distanciaKm);
            rota.setHorarioChegada(request.getHorarioPartida().plusMinutes(tempoMinutos));
            rota.setVisibilidade(request.getVisibilidade());
            rota.setStatus(StatusRota.CRIADA);
            rota.setUsuaria(usuariaLogada);
            rota.setPontoEncontro(pontoEncontro);

            rotaRepository.save(rota);

            enderecoRecenteService.registrarEnderecoRecente(
                    usuariaLogada,
                    rota.getNomeDestino(),
                    rota.getDestinoLatitude(),
                    rota.getDestinoLongitude()
            );

            ParticipacaoRota participacaoCriadora = new ParticipacaoRota();
            participacaoCriadora.setRota(rota);
            participacaoCriadora.setUsuaria(usuariaLogada);
            participacaoCriadora.setEhAdmin(true);
            participacaoCriadora.setStatus(StatusParticipacao.NO_ROTA);
            participacaoCriadora.setNotificacoesAtivas(true);
            participacaoRotaRepository.save(participacaoCriadora);

            log.info("Rota criada | rotaId={} | usuariaId={} | visibilidade={}", rota.getId(), usuariaLogada.getId(), rota.getVisibilidade());
            return new RotaCriadaDTO(rota);

        } catch (RegraNegocioException e) {
            throw e;
        } catch (Exception e) {
            log.error("Erro ao criar rota | erro={}", e.getMessage());
            throw new RegraNegocioException("Não foi possível criar a rota");
        }
    }

    private Endereco montarEnderecoDeGeocode(NominatimClient.NominatimResponse geocode) {
        NominatimClient.NominatimResponse.Address addr = geocode.address();
        Endereco endereco = new Endereco();
        endereco.setLogradouro(addr.road() != null ? addr.road() : "Não informado");
        endereco.setNumero(addr.houseNumber());
        endereco.setBairro(addr.suburb() != null ? addr.suburb() : "Não informado");
        endereco.setCidade(addr.cidadeResolvida() != null ? addr.cidadeResolvida() : "Não informado");
        endereco.setEstado(addr.state() != null ? addr.state() : "Não informado");
        endereco.setPais(addr.country() != null ? addr.country() : "Não informado");
        endereco.setCep(addr.postcode());
        return endereco;
    }
}