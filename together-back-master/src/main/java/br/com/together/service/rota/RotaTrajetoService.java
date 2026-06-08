package br.com.together.service.rota;

import br.com.together.client.GoogleRoutesClient;
import br.com.together.client.OpenRouteServiceClient;
import br.com.together.client.OsrmClient;
import br.com.together.model.RotaTrajeto;
import br.com.together.exception.RegraNegocioException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class RotaTrajetoService {

    private static final Logger log = LoggerFactory.getLogger(RotaTrajetoService.class);

    @Autowired
    private GoogleRoutesClient googleRoutesClient;

    @Autowired
    private OsrmClient osrmClient;

    @Autowired
    private OpenRouteServiceClient orsClient;

    public RotaTrajeto calcularTrajetoComWaypoint(double latOrigem, double lonOrigem,
                                                  double waypointLat, double waypointLon,
                                                  double latDestino, double lonDestino) {
        //1ª tentativa — Google Routes API
        try {
            OsrmClient.OsrmRouteResponse resposta = googleRoutesClient.calcularRotaComWaypoint(
                    latOrigem, lonOrigem,
                    waypointLat, waypointLon,
                    latDestino, lonDestino
            );
            return new RotaTrajeto(resposta.distanciaKm(), resposta.duracaoMinutos(), resposta.polyline());
        } catch (Exception e) {
            log.warn("Google Routes API (waypoint) falhou, tentando OSRM... | erro={}", e.getMessage());
        }

        //2ª tentativa — OSRM
        try {
            OsrmClient.OsrmRouteResponse resposta = osrmClient.calcularRotaComWaypoint(
                    latOrigem, lonOrigem,
                    waypointLat, waypointLon,
                    latDestino, lonDestino
            );
            return new RotaTrajeto(resposta.distanciaKm(), resposta.duracaoMinutos(), resposta.polyline());
        } catch (Exception e) {
            log.warn("OSRM (waypoint) falhou, tentando ORS... | erro={}", e.getMessage());
        }

        //3ª tentativa — OpenRouteService
        try {
            OsrmClient.OsrmRouteResponse resposta = orsClient.calcularRotaComWaypoint(
                    latOrigem, lonOrigem,
                    waypointLat, waypointLon,
                    latDestino, lonDestino
            );
            return new RotaTrajeto(resposta.distanciaKm(), resposta.duracaoMinutos(), resposta.polyline());
        } catch (Exception e) {
            log.error("ORS (waypoint) também falhou | erro={}", e.getMessage());
        }

        throw new RegraNegocioException("Não foi possível carregar rotas seguras");
    }

    public RotaTrajeto calcularTrajeto(double latOrigem, double lonOrigem,
                                       double latDestino, double lonDestino) {
        //1ª tentativa — Google Routes API
        try {
            OsrmClient.OsrmRouteResponse resposta = googleRoutesClient.calcularRota(
                    latOrigem, lonOrigem, latDestino, lonDestino
            );
            return new RotaTrajeto(resposta.distanciaKm(), resposta.duracaoMinutos(), resposta.polyline());
        } catch (Exception e) {
            log.warn("Google Routes API falhou, tentando OSRM... | erro={}", e.getMessage());
        }

        //2ª tentativa — OSRM
        try {
            OsrmClient.OsrmRouteResponse resposta = osrmClient.calcularRota(
                    latOrigem, lonOrigem, latDestino, lonDestino
            );
            return new RotaTrajeto(resposta.distanciaKm(), resposta.duracaoMinutos(), resposta.polyline());
        } catch (Exception e) {
            log.warn("OSRM falhou, tentando OpenRouteService... | erro={}", e.getMessage());
        }

        //3ª tentativa — OpenRouteService
        try {
            OsrmClient.OsrmRouteResponse resposta = orsClient.calcularRota(
                    latOrigem, lonOrigem, latDestino, lonDestino
            );
            return new RotaTrajeto(resposta.distanciaKm(), resposta.duracaoMinutos(), resposta.polyline());
        } catch (Exception e) {
            log.error("OpenRouteService também falhou | erro={}", e.getMessage());
        }

        throw new RegraNegocioException("Não foi possível carregar rotas seguras");
    }
}