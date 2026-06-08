package br.com.together.client;

import br.com.together.exception.RegraNegocioException;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.List;

@Component
public class GoogleRoutesClient {

    private static final Logger log = LoggerFactory.getLogger(GoogleRoutesClient.class);

    private static final String BASE_URL        = "https://routes.googleapis.com";
    private static final String ROUTES_ENDPOINT = "/directions/v2:computeRoutes";

    private static final String FIELD_MASK =
            "routes.duration,routes.distanceMeters,routes.polyline.encodedPolyline";

    private final RestClient routesClient;

    public GoogleRoutesClient(@Value("${google.routes.api.key}") String apiKey) {
        this.routesClient = RestClient.builder()
                .baseUrl(BASE_URL)
                .defaultHeader("Content-Type",       "application/json")
                .defaultHeader("X-Goog-Api-Key",     apiKey)
                .defaultHeader("X-Goog-FieldMask",   FIELD_MASK)
                .build();
    }

    public OsrmClient.OsrmRouteResponse calcularRota(double latOrigem, double lonOrigem,
                                                     double latDestino, double lonDestino) {
        ComputeRoutesRequest body = buildRequest(
                latOrigem, lonOrigem,
                latDestino, lonDestino,
                null
        );

        return executar(body, "direta");
    }

    public OsrmClient.OsrmRouteResponse calcularRotaComWaypoint(double latOrigem, double lonOrigem,
                                                                double waypointLat, double waypointLon,
                                                                double latDestino, double lonDestino) {
        Waypoint wp = new Waypoint(new Location(new LatLng(waypointLat, waypointLon)));
        ComputeRoutesRequest body = buildRequest(
                latOrigem, lonOrigem,
                latDestino, lonDestino,
                wp
        );

        return executar(body, "com waypoint");
    }

    private OsrmClient.OsrmRouteResponse executar(ComputeRoutesRequest body, String descricao) {
        try {
            ComputeRoutesResponse response = routesClient.post()
                    .uri(ROUTES_ENDPOINT)
                    .body(body)
                    .retrieve()
                    .body(ComputeRoutesResponse.class);

            if (response == null || response.routes() == null || response.routes().isEmpty()) {
                throw new RegraNegocioException("Nenhuma rota encontrada pela Routes API do Google");
            }

            Route route = response.routes().get(0);

            int duracaoSegundos = parseDuration(route.duration());
            double distanciaKm  = Math.round((route.distanceMeters() / 1000.0) * 10.0) / 10.0;
            int duracaoMinutos  = Math.max(1, (int) Math.ceil(duracaoSegundos / 60.0));
            String polyline = route.polyline() != null
                    ? decodificarPolyline(route.polyline().encodedPolyline())
                    : null;

            log.info("Rota {} calculada via Google Routes API | distancia={}km | duracao={}min",
                    descricao, distanciaKm, duracaoMinutos);

            return new OsrmClient.OsrmRouteResponse(distanciaKm, duracaoMinutos, polyline);

        } catch (RegraNegocioException e) {
            throw e;
        } catch (Exception e) {
            log.warn("Google Routes API falhou ({}): {}", descricao, e.getMessage());
            throw new RuntimeException("Google Routes API indisponível");
        }
    }

    private ComputeRoutesRequest buildRequest(double latO, double lonO,
                                              double latD, double lonD,
                                              Waypoint waypoint) {
        Location origem  = new Location(new LatLng(latO, lonO));
        Location destino = new Location(new LatLng(latD, lonD));

        List<Waypoint> intermediarios = waypoint != null ? List.of(waypoint) : List.of();

        return new ComputeRoutesRequest(
                new Waypoint(origem),
                new Waypoint(destino),
                intermediarios,
                "WALK",
                "METRIC"
        );
    }

    private int parseDuration(String duration) {
        if (duration == null || duration.isBlank()) return 0;
        String numeric = duration.replace("s", "").trim();
        return Integer.parseInt(numeric);
    }

    private String decodificarPolyline(String encoded) {
        if (encoded == null || encoded.isBlank()) return null;

        List<List<Double>> coordenadas = new ArrayList<>();
        int index = 0;
        int len = encoded.length();
        int lat = 0;
        int lng = 0;

        while (index < len) {
            //decodifica latitude
            int b, shift = 0, result = 0;
            do {
                b = encoded.charAt(index++) - 63;
                result |= (b & 0x1F) << shift;
                shift += 5;
            } while (b >= 0x20);
            int dLat = ((result & 1) != 0 ? ~(result >> 1) : (result >> 1));
            lat += dLat;

            //decodifica longitude
            shift = 0;
            result = 0;
            do {
                b = encoded.charAt(index++) - 63;
                result |= (b & 0x1F) << shift;
                shift += 5;
            } while (b >= 0x20);
            int dLng = ((result & 1) != 0 ? ~(result >> 1) : (result >> 1));
            lng += dLng;

            double latDecimal = lat / 1e5;
            double lonDecimal = lng / 1e5;

            coordenadas.add(List.of(lonDecimal, latDecimal));
        }

        return coordenadas.toString();
    }

    private record ComputeRoutesRequest(
            Waypoint origin,
            Waypoint destination,
            List<Waypoint> intermediates,
            String travelMode,
            String units
    ) {}

    private record Waypoint(Location location) {}

    private record Location(LatLng latLng) {}

    private record LatLng(double latitude, double longitude) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record ComputeRoutesResponse(List<Route> routes) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record Route(
            String duration,         //"300s"
            int distanceMeters,
            Polyline polyline
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record Polyline(String encodedPolyline) {}
}