package br.com.together.client;

import br.com.together.exception.RegraNegocioException;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

@Component
public class NominatimClient {

    private static final Logger log = LoggerFactory.getLogger(NominatimClient.class);

    private final RestClient nominatimClient;
    private final RestClient photonClient;

    public NominatimClient() {
        this.nominatimClient = RestClient.builder()
                .baseUrl("https://nominatim.openstreetmap.org")
                .defaultHeader("User-Agent", "together-mulheres-app/1.0")
                .defaultHeader("Accept-Language", "pt-BR")
                .build();

        this.photonClient = RestClient.builder()
                .baseUrl("https://photon.komoot.io")
                .defaultHeader("User-Agent", "together-mulheres-app/1.0")
                .build();
    }

    public NominatimResponse reverseGeocode(double latitude, double longitude) {
        try {
            Thread.sleep(1100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        try {
            NominatimResponse response = nominatimClient.get()
                    .uri("/reverse?lat={lat}&lon={lon}&format=json", latitude, longitude)
                    .retrieve()
                    .body(NominatimResponse.class);

            log.info("Reverse geocoding via Nominatim | lat={} | lon={}", latitude, longitude);
            return response;

        } catch (Exception e) {
            log.warn("Nominatim falhou ({}), tentando Photon...", e.getMessage());
            return reverseGeocodeViaPhoton(latitude, longitude);
        }
    }

    private NominatimResponse reverseGeocodeViaPhoton(double latitude, double longitude) {
        try {
            PhotonResponse photon = photonClient.get()
                    .uri("/reverse?lat={lat}&lon={lon}&limit=1&lang=pt", latitude, longitude)
                    .retrieve()
                    .body(PhotonResponse.class);

            if (photon == null || photon.features() == null || photon.features().isEmpty()) {
                throw new RegraNegocioException("Nenhum endereço encontrado para as coordenadas informadas.");
            }

            PhotonResponse.Feature feature = photon.features().get(0);
            PhotonResponse.Properties props = feature.properties();

            log.info("Reverse geocoding via Photon | lat={} | lon={}", latitude, longitude);

            NominatimResponse.Address address = new NominatimResponse.Address(
                    props.street(),
                    props.district(),
                    props.city(),
                    null,
                    null,
                    props.state(),
                    props.country(),
                    props.postcode(),
                    props.housenumber()
            );

            return new NominatimResponse(props.name(), address);

        } catch (RegraNegocioException e) {
            throw e;
        } catch (Exception e) {
            log.error("Photon também falhou: {}", e.getMessage());
            throw new RegraNegocioException(
                    "Serviço de geolocalização temporariamente indisponível. Tente novamente em alguns segundos."
            );
        }
    }

    //Nominatim response

    public record NominatimResponse(
            String displayName,
            Address address
    ) {
        public record Address(
                String road,
                String suburb,
                String city,
                String town,
                String village,
                String state,
                String country,
                String postcode,
                @JsonProperty("house_number") String houseNumber
        ) {
            public String cidadeResolvida() {
                if (city != null) return city;
                if (town != null) return town;
                return village;
            }
        }
    }

    //Photon response

    public record PhotonResponse(
            List<Feature> features
    ) {
        public record Feature(
                Properties properties
        ) {}

        public record Properties(
                String name,
                String street,
                String district,
                String city,
                String state,
                String country,
                String postcode,
                String housenumber
        ) {}
    }
}