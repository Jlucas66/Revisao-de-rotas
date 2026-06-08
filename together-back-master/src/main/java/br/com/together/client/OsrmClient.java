package br.com.together.client;

import br.com.together.exception.RegraNegocioException;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

@Component
public class OsrmClient {

    private static final Logger log = LoggerFactory.getLogger(OsrmClient.class);

    private final RestClient osrmClient;

    public OsrmClient() {
        this.osrmClient = RestClient.builder()
                .baseUrl("http://router.project-osrm.org")
                .defaultHeader("User-Agent", "together-mulheres-app/1.0")
                .build();
    }

    public OsrmRouteResponse calcularRota(double latOrigem, double lonOrigem,
                                          double latDestino, double lonDestino) {
        try {
            String uri = "/route/v1/foot/{lonO},{latO};{lonD},{latD}?overview=full&geometries=geojson";

            OsrmResponse response = osrmClient.get()
                    .uri(uri, lonOrigem, latOrigem, lonDestino, latDestino)
                    .retrieve()
                    .body(OsrmResponse.class);

            if (response == null || response.routes() == null || response.routes().isEmpty()) {
                throw new RegraNegocioException("Nenhuma rota encontrada pelo OSRM");
            }

            OsrmRoute route = response.routes().get(0);
            double distanciaKm = Math.round((route.distance() / 1000.0) * 10.0) / 10.0;
            int duracaoMinutos = Math.max(1, (int) Math.ceil(route.duration() / 60.0));
            String polyline = extrairPolyline(route);

            log.info("Rota calculada via OSRM | distancia={}km | duracao={}min", distanciaKm, duracaoMinutos);
            return new OsrmRouteResponse(distanciaKm, duracaoMinutos, polyline);

        } catch (RegraNegocioException e) {
            throw e;
        } catch (Exception e) {
            log.warn("OSRM falhou: {}", e.getMessage());
            throw new RuntimeException("OSRM indisponível");
        }
    }

    private String extrairPolyline(OsrmRoute route) {
        if (route.geometry() == null || route.geometry().coordinates() == null) return null;
        //retorna as coordenadas como string JSON simples
        return route.geometry().coordinates().toString();
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record OsrmResponse(List<OsrmRoute> routes) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record OsrmRoute(
            double distance,
            double duration,
            OsrmGeometry geometry
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record OsrmGeometry(
            List<List<Double>> coordinates
    ) {}

    public record OsrmRouteResponse(
            double distanciaKm,
            int duracaoMinutos,
            String polyline
    ) {}

    public OsrmRouteResponse calcularRotaComWaypoint(double latOrigem, double lonOrigem,
                                                     double waypointLat, double waypointLon,
                                                     double latDestino, double lonDestino) {
        try {
            String uri = "/route/v1/foot/{lonO},{latO};{lonW},{latW};{lonD},{latD}" +
                    "?overview=full&geometries=geojson";

            OsrmResponse response = osrmClient.get()
                    .uri(uri,
                            lonOrigem, latOrigem,
                            waypointLon, waypointLat,
                            lonDestino, latDestino)
                    .retrieve()
                    .body(OsrmResponse.class);

            if (response == null || response.routes() == null || response.routes().isEmpty()) {
                throw new RegraNegocioException("Nenhuma rota encontrada pelo OSRM");
            }

            OsrmRoute route = response.routes().get(0);
            double distanciaKm = Math.round((route.distance() / 1000.0) * 10.0) / 10.0;
            int duracaoMinutos = Math.max(1, (int) Math.ceil(route.duration() / 60.0));
            String polyline = extrairPolyline(route);

            log.info("Rota com waypoint calculada via OSRM | distancia={}km | duracao={}min",
                    distanciaKm, duracaoMinutos);

            return new OsrmRouteResponse(distanciaKm, duracaoMinutos, polyline);

        } catch (RegraNegocioException e) {
            throw e;
        } catch (Exception e) {
            log.warn("OSRM (waypoint) falhou: {}", e.getMessage());
            throw new RuntimeException("OSRM indisponível");
        }
    }
}