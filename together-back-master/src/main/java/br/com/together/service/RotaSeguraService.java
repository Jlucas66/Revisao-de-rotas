package br.com.together.service;

import br.com.together.model.RotaTrajeto;
import br.com.together.dto.*;
import br.com.together.dto.response.IniciarRotaResponse;
import br.com.together.dto.response.PlanejarRotaSeguraResponse;
import br.com.together.exception.RegraNegocioException;
import br.com.together.model.*;
import br.com.together.repository.RelatoRepository;
import br.com.together.repository.RotaRepository;
import br.com.together.request.PlanejarRotaSeguraRequest;
import br.com.together.service.rota.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.*;

@Service
public class RotaSeguraService {

    private static final Logger log = LoggerFactory.getLogger(RotaSeguraService.class);

    private static final double RAIO_BUSCA_KM = 0.3;

    private static final Map<NivelRiscoEnum, Integer> PESO_RISCO = Map.of(
            NivelRiscoEnum.BAIXO,    5,
            NivelRiscoEnum.MEDIO,   15,
            NivelRiscoEnum.ALTO,    30,
            NivelRiscoEnum.CRITICO, 50
    );

    @Autowired private RotaTrajetoService rotaTrajetoService;
    @Autowired private RelatoRepository relatoRepository;
    @Autowired private RotaRepository rotaRepository;
    @Autowired private CalcularWaypointDesvioService waypointService;
    @Autowired private RotaPlanejadaService rotaPlanejadaService;

    @Transactional
    public PlanejarRotaSeguraResponse planejarRota(PlanejarRotaSeguraRequest request) {
        Usuaria usuaria = obterUsuariaLogada();

        double latOrigem  = request.getOrigem().getLatitude().doubleValue();
        double lonOrigem  = request.getOrigem().getLongitude().doubleValue();
        double latDestino = request.getDestino().getLatitude().doubleValue();
        double lonDestino = request.getDestino().getLongitude().doubleValue();

        log.info("Planejamento de rota segura | usuaria={} | preferencia={}", usuaria.getId(), request.getPreferencia());

        List<Relato> relatosProximos = buscarRelatosNoTrajeto(latOrigem, lonOrigem, latDestino, lonDestino);
        double[] centroide = waypointService.calcularCentroideRisco(relatosProximos);

        RotaTrajeto trajetoRapido = rotaTrajetoService.calcularTrajeto(latOrigem, lonOrigem, latDestino, lonDestino);

        RotaTrajeto trajetoSeguro = calcularTrajetoComDesvio(
                latOrigem, lonOrigem, latDestino, lonDestino, centroide, true
        );
        RotaTrajeto trajetoEquilibrado = calcularTrajetoComDesvio(
                latOrigem, lonOrigem, latDestino, lonDestino, centroide, false
        );

        List<Relato> relatosRapido = relatosProximos;
        List<Relato> relatosSeguro = filtrarRelatosDoTrajeto(trajetoSeguro, relatosProximos, latOrigem, lonOrigem, latDestino, lonDestino);
        List<Relato> relatosEquilibrado = filtrarRelatosDoTrajeto(trajetoEquilibrado, relatosProximos, latOrigem, lonOrigem, latDestino, lonDestino);

        RotaSeguraDTO maisRapida = montarDTO("Rota mais rápida",  trajetoRapido,      relatosRapido,      latOrigem, lonOrigem, latDestino, lonDestino, PreferenciaRota.MAIS_RAPIDA);
        RotaSeguraDTO maisSeguera = montarDTO("Rota mais segura",  trajetoSeguro,      relatosSeguro,      latOrigem, lonOrigem, latDestino, lonDestino, PreferenciaRota.MAIS_SEGURA);
        RotaSeguraDTO equilibrada = montarDTO("Rota equilibrada",  trajetoEquilibrado, relatosEquilibrado, latOrigem, lonOrigem, latDestino, lonDestino, PreferenciaRota.EQUILIBRADA);

        //persiste cada opção como RotaPlanejada separada
        List<RotaSeguraDTO> opcoes = new ArrayList<>(List.of(maisSeguera, equilibrada, maisRapida));
        List<RotaSeguraDTO> opcoesComId = opcoes.stream()
                .map(dto -> {
                    RotaPlanejada salva = rotaPlanejadaService.salvar(dto, request, usuaria);
                    return dto.comId(salva.getId());
                })
                .sorted(Comparator.comparingInt(r -> r.preferencia() == request.getPreferencia() ? 0 : 1))
                .toList();

        return new PlanejarRotaSeguraResponse(opcoesComId);
    }

    public List<RotaPlanejadaDTO> listarRotasPlanejadas() {
        Usuaria usuaria = obterUsuariaLogada();
        return rotaPlanejadaService.listarPendentes(usuaria.getId())
                .stream()
                .map(RotaPlanejadaDTO::new)
                .toList();
    }

    @Transactional
    public IniciarRotaResponse iniciarRota(String rotaPlanejadaId) {
        Usuaria usuaria = obterUsuariaLogada();

        RotaPlanejada planejada = rotaPlanejadaService.buscarPendentePorId(rotaPlanejadaId, usuaria.getId());

        Rota rota = new Rota();
        rota.setNome(planejada.getNome());
        rota.setOrigemLatitude(planejada.getOrigemLongitude());
        rota.setOrigemLongitude(planejada.getOrigemLongitude());
        rota.setNomeOrigem(planejada.getNomeOrigem());
        rota.setDestinoLatitude(planejada.getDestinoLatitude());
        rota.setDestinoLongitude(planejada.getDestinoLongitude());
        rota.setNomeDestino(planejada.getNomeDestino());
        rota.setTempoEstimado(planejada.getTempoEstimado());
        rota.setDistanciaEstimada(planejada.getDistanciaEstimada());
        rota.setHorarioPartida(OffsetDateTime.now(ZoneId.of("America/Sao_Paulo")));
        rota.setStatus(StatusRota.EM_ANDAMENTO);
        rota.setVisibilidade(VisibilidadeRota.PRIVADA);
        rota.setUsuaria(usuaria);

        Rota rotaSalva = rotaRepository.save(rota);
        rotaPlanejadaService.marcarComoIniciada(planejada);

        log.info("Rota iniciada | rotaId={} | rotaPlanejadaId={} | usuaria={}", rotaSalva.getId(), rotaPlanejadaId, usuaria.getId());

        return new IniciarRotaResponse("Rota iniciada com sucesso", rotaSalva.getId(), rotaSalva.getStatus());
    }

    private RotaTrajeto calcularTrajetoComDesvio(double latO, double lonO, double latD, double lonD,
                                                 double[] centroide, boolean desvioTotal) {
        if (centroide == null) return rotaTrajetoService.calcularTrajeto(latO, lonO, latD, lonD);

        double[] wp = desvioTotal
                ? waypointService.waypointSeguro(latO, lonO, latD, lonD, centroide)
                : waypointService.waypointEquilibrado(latO, lonO, latD, lonD, centroide);

        return rotaTrajetoService.calcularTrajetoComWaypoint(latO, lonO, wp[0], wp[1], latD, lonD);
    }

    private RotaSeguraDTO montarDTO(String nome, RotaTrajeto trajeto, List<Relato> relatos,
                                    double latO, double lonO, double latD, double lonD,
                                    PreferenciaRota preferencia) {
        int pontuacao = calcularPontuacaoSeguranca(relatos);
        return new RotaSeguraDTO(
                UUID.randomUUID().toString(),
                nome,
                resolverNivelSeguranca(pontuacao),
                pontuacao,
                trajeto.duracaoMinutos(),
                trajeto.distanciaKm(),
                trajeto.polyline(),
                relatos.size(),
                contarAreasRisco(relatos),
                montarAlertas(relatos, latO, lonO, latD, lonD),
                montarRecomendacoes(relatos),
                preferencia
        );
    }

    private List<Relato> filtrarRelatosDoTrajeto(RotaTrajeto trajeto, List<Relato> todosRelatos,
                                                 double latO, double lonO, double latD, double lonD) {
        double margem = RAIO_BUSCA_KM * 0.005;
        double latMin = Math.min(latO, latD) - margem;
        double latMax = Math.max(latO, latD) + margem;
        double lonMin = Math.min(lonO, lonD) - margem;
        double lonMax = Math.max(lonO, lonD) + margem;

        return todosRelatos.stream()
                .filter(r -> {
                    double lat = r.getLatitude().doubleValue();
                    double lon = r.getLongitude().doubleValue();
                    return lat >= latMin && lat <= latMax && lon >= lonMin && lon <= lonMax;
                })
                .toList();
    }

    private List<Relato> buscarRelatosNoTrajeto(double latO, double lonO, double latD, double lonD) {
        double margem = RAIO_BUSCA_KM * 0.009;
        double latMin = Math.min(latO, latD) - margem;
        double latMax = Math.max(latO, latD) + margem;
        double lonMin = Math.min(lonO, lonD) - margem;
        double lonMax = Math.max(lonO, lonD) + margem;

        OffsetDateTime desde = OffsetDateTime.now(ZoneId.of("America/Sao_Paulo")).minusDays(30);

        return relatoRepository.buscarPorBoundingBox(
                        BigDecimal.valueOf(latMin), BigDecimal.valueOf(latMax),
                        BigDecimal.valueOf(lonMin), BigDecimal.valueOf(lonMax),
                        null, desde)
                .stream()
                .filter(r -> r.getStatus() == StatusRelatoEnum.ATIVO)
                .toList();
    }

    private int calcularPontuacaoSeguranca(List<Relato> relatos) {
        if (relatos.isEmpty()) return 100;
        int penalidade = relatos.stream()
                .mapToInt(r -> PESO_RISCO.getOrDefault(r.getNivelRisco(), 10))
                .sum();
        return Math.max(0, 100 - penalidade);
    }

    private String resolverNivelSeguranca(int pontuacao) {
        if (pontuacao >= 80) return "ALTO";
        if (pontuacao >= 50) return "MEDIO";
        if (pontuacao >= 20) return "BAIXO";
        return "CRITICO";
    }

    private int contarAreasRisco(List<Relato> relatos) {
        return (int) relatos.stream()
                .filter(r -> r.getNivelRisco() == NivelRiscoEnum.ALTO || r.getNivelRisco() == NivelRiscoEnum.CRITICO)
                .count();
    }

    private List<AlertaRotaDTO> montarAlertas(List<Relato> relatos,
                                              double latO, double lonO, double latD, double lonD) {
        double latMedio = (latO + latD) / 2;
        double lonMedio = (lonO + lonD) / 2;

        return relatos.stream()
                .map(relato -> {
                    double distancia = calcularDistanciaKm(
                            relato.getLatitude().doubleValue(),
                            relato.getLongitude().doubleValue(),
                            latMedio, lonMedio
                    ) * 1000;

                    String descricao = "Ocorrência próxima ao trajeto";
                    if (relato.getNivelRisco() == NivelRiscoEnum.CRITICO) {
                        descricao = "Ocorrência crítica próxima ao trajeto — recomenda-se desviar";
                    } else if (relato.getNivelRisco() == NivelRiscoEnum.ALTO) {
                        descricao = "Ocorrência de alto risco próxima ao trajeto";
                    }

                    return new AlertaRotaDTO(relato.getTipo(), descricao, Math.round(distancia));
                })
                .sorted(Comparator.comparingDouble(AlertaRotaDTO::distanciaDoTrajeto))
                .toList();
    }

    private List<String> montarRecomendacoes(List<Relato> relatos) {
        Set<String> recomendacoes = new LinkedHashSet<>();

        boolean temAssalto    = relatos.stream().anyMatch(r -> r.getTipo() == TipoRelatoEnum.ASSALTO);
        boolean temAssedio    = relatos.stream().anyMatch(r -> r.getTipo() == TipoRelatoEnum.ASSEDIO);
        boolean temIluminacao = relatos.stream().anyMatch(r -> r.getTipo() == TipoRelatoEnum.ILUMINACAO_PRECARIA);
        boolean temCritico    = relatos.stream().anyMatch(r -> r.getNivelRisco() == NivelRiscoEnum.CRITICO);

        if (temCritico)    recomendacoes.add("Evite este trajeto. Considere uma rota alternativa mais segura.");
        if (temAssalto)    recomendacoes.add("Mantenha objetos de valor fora de vista e prefira vias movimentadas.");
        if (temAssedio)    recomendacoes.add("Prefira caminhar acompanhada neste trajeto.");
        if (temIluminacao) recomendacoes.add("Evite este trajeto no período noturno devido à iluminação precária.");

        if (relatos.isEmpty()) {
            recomendacoes.add("Nenhuma ocorrência registrada neste trajeto nos últimos 30 dias.");
            recomendacoes.add("Mantenha-se atenta ao ambiente ao redor.");
        }

        recomendacoes.add("Em caso de emergência, ligue 190 (Polícia) ou 180 (Central da Mulher).");
        return new ArrayList<>(recomendacoes);
    }

    private double calcularDistanciaKm(double lat1, double lon1, double lat2, double lon2) {
        final double RAIO_TERRA_KM = 6371.0;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return RAIO_TERRA_KM * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }

    private Usuaria obterUsuariaLogada() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof Usuaria)) {
            throw new RegraNegocioException("Apenas usuárias autenticadas podem planejar rotas seguras");
        }
        return (Usuaria) authentication.getPrincipal();
    }
}