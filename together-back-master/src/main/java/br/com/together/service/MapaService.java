package br.com.together.service;

import br.com.together.dto.*;
import br.com.together.dto.response.CamadasResponse;
import br.com.together.model.CamadaMapaEnum;
import br.com.together.model.Relato;
import br.com.together.repository.RelatoRepository;
import br.com.together.request.FiltroMapaRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class MapaService {

    private static final Logger log = LoggerFactory.getLogger(MapaService.class);

    static final double RAIO_MAXIMO_METROS = 50_000;
    static final double METROS_POR_GRAU = 111_320.0;

    @Autowired
    private RelatoRepository relatoRepository;

    @Transactional(readOnly = true)
    public List<RelatoMapaDTO> buscarOcorrencias(FiltroMapaRequest filtro) {
        validarRaio(filtro.getRaioMetros());

        log.info("Buscando ocorrências | tipo={} | periodo={} | raio={}m",
                filtro.getTipo(), filtro.getPeriodo(), filtro.getRaioMetros());

        BoundingBox box = calcularBoundingBox(
                filtro.getLatitude().doubleValue(),
                filtro.getLongitude().doubleValue(),
                filtro.getRaioMetros()
        );

        String tipoStr = filtro.getTipo() != null ? filtro.getTipo().name() : null;

        List<Relato> candidatos = relatoRepository.buscarPorBoundingBox(
                box.latMin(), box.latMax(),
                box.lonMin(), box.lonMax(),
                tipoStr,
                filtro.getPeriodo()
        );

        double latRef = filtro.getLatitude().doubleValue();
        double lonRef = filtro.getLongitude().doubleValue();

        List<RelatoMapaDTO> resultado = candidatos.stream()
                .filter(r -> distanciaMetros(
                        latRef, lonRef,
                        r.getLatitude().doubleValue(),
                        r.getLongitude().doubleValue()
                ) <= filtro.getRaioMetros())
                .map(RelatoMapaDTO::new)
                .toList();

        log.info("Ocorrências retornadas: {}", resultado.size());

        return resultado;
    }

    @Transactional(readOnly = true)
    public List<PontoCalorDTO> buscarHeatmap(FiltroMapaRequest filtro) {
        validarRaio(filtro.getRaioMetros());

        log.info("Buscando heatmap | periodo={} | raio={}m",
                filtro.getPeriodo(), filtro.getRaioMetros());

        BoundingBox box = calcularBoundingBox(
                filtro.getLatitude().doubleValue(),
                filtro.getLongitude().doubleValue(),
                filtro.getRaioMetros()
        );

        List<Relato> candidatos = relatoRepository.buscarPorBoundingBox(
                box.latMin(), box.latMax(),
                box.lonMin(), box.lonMax(),
                null,
                filtro.getPeriodo()
        );

        double latRef = filtro.getLatitude().doubleValue();
        double lonRef = filtro.getLongitude().doubleValue();

        List<PontoCalorDTO> resultado = candidatos.stream()
                .filter(r -> distanciaMetros(
                        latRef, lonRef,
                        r.getLatitude().doubleValue(),
                        r.getLongitude().doubleValue()
                ) <= filtro.getRaioMetros())
                .collect(Collectors.groupingBy(
                        r -> celulaHeatmap(
                                r.getLatitude().doubleValue(),
                                r.getLongitude().doubleValue()
                        ),
                        Collectors.counting()
                ))
                .entrySet().stream()
                .map(e -> new PontoCalorDTO(
                        BigDecimal.valueOf(e.getKey()[0]),
                        BigDecimal.valueOf(e.getKey()[1]),
                        e.getValue().intValue()
                ))
                .toList();

        log.info("Pontos de calor retornados: {}", resultado.size());

        return resultado;
    }

    @Transactional(readOnly = true)
    public List<PresencaDTO> buscarPresenca(FiltroMapaRequest filtro) {
        log.info("Buscando presença | raio={}m", filtro.getRaioMetros());
        return List.of();
    }

    private void validarRaio(double raio) {
        if (raio > RAIO_MAXIMO_METROS) {
            log.warn("Raio excedido: {}m (máximo {}m)", raio, RAIO_MAXIMO_METROS);
            throw new IllegalArgumentException(
                    "Raio máximo permitido é " + (int) (RAIO_MAXIMO_METROS / 1000) + " km"
            );
        }
    }

    private BoundingBox calcularBoundingBox(double lat, double lon, double raioMetros) {
        double deltaLat = raioMetros / METROS_POR_GRAU;
        double deltaLon = raioMetros / (METROS_POR_GRAU * Math.cos(Math.toRadians(lat)));

        return new BoundingBox(
                BigDecimal.valueOf(lat - deltaLat),
                BigDecimal.valueOf(lat + deltaLat),
                BigDecimal.valueOf(lon - deltaLon),
                BigDecimal.valueOf(lon + deltaLon)
        );
    }

    public double distanciaMetros(double lat1, double lon1, double lat2, double lon2) {
        final double R = 6_371_000;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return R * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }

    private double[] celulaHeatmap(double lat, double lon) {
        double fator = 1000.0;
        return new double[]{
                Math.round(lat * fator) / fator,
                Math.round(lon * fator) / fator
        };
    }

    private record BoundingBox(
            BigDecimal latMin, BigDecimal latMax,
            BigDecimal lonMin, BigDecimal lonMax
    ) {}

    @Transactional(readOnly = true)
    public CamadasResponse buscarCamada(CamadaMapaEnum layer, FiltroMapaRequest filtro) {
        log.info("Camada solicitada: {} | raio={}m | tipo={} | periodo={}",
                layer, filtro.getRaioMetros(), filtro.getTipo(), filtro.getPeriodo());

        return switch (layer) {
            case OCCURRENCES -> {
                validarRaio(filtro.getRaioMetros());

                BoundingBox box = calcularBoundingBox(
                        filtro.getLatitude().doubleValue(),
                        filtro.getLongitude().doubleValue(),
                        filtro.getRaioMetros()
                );

                String tipoStr = filtro.getTipo() != null ? filtro.getTipo().name() : null;
                double latRef  = filtro.getLatitude().doubleValue();
                double lonRef  = filtro.getLongitude().doubleValue();

                List<ItemHeatmapDTO> itens = relatoRepository.buscarPorBoundingBox(
                                box.latMin(), box.latMax(),
                                box.lonMin(), box.lonMax(),
                                tipoStr,
                                filtro.getPeriodo()
                        ).stream()
                        .filter(r -> distanciaMetros(
                                latRef, lonRef,
                                r.getLatitude().doubleValue(),
                                r.getLongitude().doubleValue()
                        ) <= filtro.getRaioMetros())
                        .map(ItemHeatmapDTO::deRelato)
                        .toList();

                log.info("OCCURRENCES retornadas: {}", itens.size());
                yield new CamadasResponse(CamadaMapaEnum.OCCURRENCES, itens);
            }

            case PRESENCE -> {
                log.info("PRESENCE solicitada - implementação pendente por causa da sprint de localização)");
                yield new CamadasResponse(CamadaMapaEnum.PRESENCE, List.of());
            }
        };
    }

    /**
     * Busca endereços/pontos de interesse por texto para geocodificação.
     * Necessário para o frontend permitir buscas de locais.
     * Versão simplificada com pontos de referência pré-definidos.
     * 
     * Em produção: integrar com APIs reais (Google Maps, OpenStreetMap, Azure Maps)
     * 
     * @param query Termo de busca
     * @return Lista de resultados com coordenadas
     */
    public List<GeocodeResultadoDTO> buscarEnderecoPorTexto(String query) {
        if (query == null || query.trim().isEmpty()) {
            log.warn("Busca de geocodificação recebida com query vazia");
            return new ArrayList<>();
        }

        log.info("Busca de geocodificação | Query: {}", query);

        // Pontos de referência em Recife
        List<GeocodeResultadoDTO> pontos = List.of(
            new GeocodeResultadoDTO("Praça do Derby", BigDecimal.valueOf(-8.0463), BigDecimal.valueOf(-34.8770), 
                                    "Av. Beira Mar, Recife", "Brasil", "Pernambuco", "Recife"),
            new GeocodeResultadoDTO("Marco Zero", BigDecimal.valueOf(-8.0431), BigDecimal.valueOf(-34.8713), 
                                    "Pça. Rio Branco, 100, Recife", "Brasil", "Pernambuco", "Recife"),
            new GeocodeResultadoDTO("Forte de Brum", BigDecimal.valueOf(-8.0439), BigDecimal.valueOf(-34.8738), 
                                    "Av. Alfredo Lisboa, Recife", "Brasil", "Pernambuco", "Recife"),
            new GeocodeResultadoDTO("Pátio de São Pedro", BigDecimal.valueOf(-8.0461), BigDecimal.valueOf(-34.8727), 
                                    "Rua de São Pedro, 65, Recife", "Brasil", "Pernambuco", "Recife"),
            new GeocodeResultadoDTO("Rua Bom Jesus", BigDecimal.valueOf(-8.0456), BigDecimal.valueOf(-34.8719), 
                                    "Rua Bom Jesus, Recife", "Brasil", "Pernambuco", "Recife")
        );

        String queryLower = query.toLowerCase().trim();
        List<GeocodeResultadoDTO> resultado = pontos.stream()
            .filter(p -> p.getNomeLocal().toLowerCase().contains(queryLower) ||
                        p.getEndereco().toLowerCase().contains(queryLower) ||
                        p.getCidade().toLowerCase().contains(queryLower))
            .collect(Collectors.toList());

        log.info("Resultados de geocodificação encontrados | Query: {} | Total: {}", query, resultado.size());
        return resultado;
    }
}