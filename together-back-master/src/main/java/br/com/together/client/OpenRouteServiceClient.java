package br.com.together.client;

import br.com.together.exception.RegraNegocioException;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Component
public class OpenRouteServiceClient {

    private static final Logger log = LoggerFactory.getLogger(OpenRouteServiceClient.class);

    private final RestClient orsClient;

    @Value("${openrouteservice.api.key}")
    private String apiKey;

    public OpenRouteServiceClient(@Value("${openrouteservice.api.url}") String baseUrl) {
        this.orsClient = RestClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader("User-Agent", "together-mulheres-app/1.0")
                .build();
    }

    public OsrmClient.OsrmRouteResponse calcularRota(double latOrigem, double lonOrigem,
                                                     double latDestino, double lonDestino) {
        try {
            Map<String, Object> body = Map.of(
                    "coordinates", List.of(
                            List.of(lonOrigem, latOrigem),
                            List.of(lonDestino, latDestino)
                    )
            );

            OrsResponse response = orsClient.post()
                    .uri("/v2/directions/foot-walking/geojson")
                    .header("Authorization", apiKey)
                    .header("Content-Type", "application/json")
                    .body(body)
                    .retrieve()
                    .body(OrsResponse.class);

            if (response == null || response.features() == null || response.features().isEmpty()) {
                throw new RegraNegocioException("Nenhuma rota encontrada pelo OpenRouteService");
            }

            OrsFeature feature = response.features().get(0);
            OrsProperties props = feature.properties();
            OrsSegment segment = props.segments().get(0);

            double distanciaKm = Math.round((segment.distance() / 1000.0) * 10.0) / 10.0;
            int duracaoMinutos = Math.max(1, (int) Math.ceil(segment.duration() / 60.0));
            String polyline = feature.geometry().coordinates().toString();

            log.info("Rota calculada via OpenRouteService | distancia={}km | duracao={}min",
                    distanciaKm, duracaoMinutos);

            return new OsrmClient.OsrmRouteResponse(distanciaKm, duracaoMinutos, polyline);

        } catch (RegraNegocioException e) {
            throw e;
        } catch (Exception e) {
            log.warn("OpenRouteService falhou: {}", e.getMessage());
            throw new RuntimeException("OpenRouteService indisponível");
        }
    }

    public OsrmClient.OsrmRouteResponse calcularRotaComWaypoint(double latOrigem, double lonOrigem,
                                                                double waypointLat, double waypointLon,
                                                                double latDestino, double lonDestino) {
        try {
            Map<String, Object> body = Map.of(
                    "coordinates", List.of(
                            List.of(lonOrigem,   latOrigem),
                            List.of(waypointLon, waypointLat),
                            List.of(lonDestino,  latDestino)
                    )
            );

            OrsResponse response = orsClient.post()
                    .uri("/v2/directions/foot-walking/geojson")
                    .header("Authorization", apiKey)
                    .header("Content-Type", "application/json")
                    .body(body)
                    .retrieve()
                    .body(OrsResponse.class);

            if (response == null || response.features() == null || response.features().isEmpty()) {
                throw new RegraNegocioException("Nenhuma rota encontrada pelo OpenRouteService");
            }

            OrsFeature feature = response.features().get(0);
            OrsProperties props = feature.properties();

            //soma distância e duração de todos os segmentos
            double distanciaTotal = props.segments().stream()
                    .mapToDouble(OrsSegment::distance).sum();
            double duracaoTotal = props.segments().stream()
                    .mapToDouble(OrsSegment::duration).sum();

            double distanciaKm = Math.round((distanciaTotal / 1000.0) * 10.0) / 10.0;
            int duracaoMinutos = Math.max(1, (int) Math.ceil(duracaoTotal / 60.0));
            String polyline = feature.geometry().coordinates().toString();

            log.info("Rota com waypoint calculada via ORS | distancia={}km | duracao={}min",
                    distanciaKm, duracaoMinutos);

            return new OsrmClient.OsrmRouteResponse(distanciaKm, duracaoMinutos, polyline);

        } catch (RegraNegocioException e) {
            throw e;
        } catch (Exception e) {
            log.warn("OpenRouteService (waypoint) falhou: {}", e.getMessage());
            throw new RuntimeException("OpenRouteService indisponível");
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record OrsResponse(List<OrsFeature> features) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record OrsFeature(OrsGeometry geometry, OrsProperties properties) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record OrsGeometry(List<List<Double>> coordinates) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record OrsProperties(List<OrsSegment> segments) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record OrsSegment(double distance, double duration) {}
}