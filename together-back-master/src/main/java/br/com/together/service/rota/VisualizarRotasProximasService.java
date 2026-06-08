package br.com.together.service.rota;

import br.com.together.dto.*;
import br.com.together.exception.RegraNegocioException;
import br.com.together.model.*;
import br.com.together.repository.*;
import br.com.together.request.*;
import br.com.together.service.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class VisualizarRotasProximasService {

    private static final Logger log = LoggerFactory.getLogger(VisualizarRotasProximasService.class);

    private static final List<StatusRota> STATUS_VISIVEIS = List.of(
            StatusRota.CRIADA,
            StatusRota.EM_ANDAMENTO
    );

    @Autowired private RotaRepository rotaRepository;

    @Autowired
    private ConexaoRepository conexaoRepository;

    @Lazy
    @Autowired
    private RotaService rotaService;

    // Alterado para PaginacaoDTO para respeitar a UC29
    public PaginacaoDTO<RotaProximaDTO> buscarRotasProximas(RotasProximasRequest request) {

        // Validações de parâmetros de entrada
        validarParametrosDeEntrada(request);

        Usuaria usuariaLogada = rotaService.obterUsuariaLogada();

        log.info("Buscando rotas proximas. lat={}, lon={}, raio={}m, busca='{}', ordenacao={}",
                request.getLatitude(), request.getLongitude(), request.getRaio(),
                request.getBusca(), request.getOrdenacao());

        processarAtalhosDeHorario(request);

        List<Rota> candidatas =
                rotaRepository.buscarRotasProximasComBuscaInteligente(
                        request.getLatitude().doubleValue(),
                        request.getLongitude().doubleValue(),
                        request.getRaio().doubleValue(),
                        request.getBusca(),
                        STATUS_VISIVEIS.stream().map(Enum::name).toList()
                );

        List<RotaProximaDTO> itens = candidatas.stream()
                .filter(rota -> filtrarPorVisibilidade(rota, usuariaLogada))
                .filter(rota -> filtrarPorBuscaTextual(rota, request.getBusca()))
                .filter(rota -> filtrarPorHorario(rota, request))
                .filter(rota -> filtrarPorVisibilidadeSolicitada(rota, request.getVisibilidade()))
                .map(rota -> toDTO(rota, request.getLatitude(), request.getLongitude()))
                .filter(dto -> filtrarPorDistanciaMaxima(dto, request.getDistanciaMaxima()))
                .collect(Collectors.toList());

        // Lança exceção se vazio, conforme contrato
        if (itens.isEmpty()) {
            throw new RegraNegocioException("Nenhuma rota encontrada para os filtros selecionados");
        }

        ordenar(itens, request.getOrdenacao());

        // Processo de Paginação em Memória
        int page = request.getPage();
        int size = request.getSize();
        int totalElements = itens.size();
        int totalPages = (int) Math.ceil((double) totalElements / size);

        int start = Math.min(page * size, totalElements);
        int end = Math.min(start + size, totalElements);
        List<RotaProximaDTO> paginatedItens = itens.subList(start, end);

        boolean isLast = page >= totalPages - 1;
        return new PaginacaoDTO<>(paginatedItens, page, totalPages, (long) totalElements, size, isLast);
    }

    private void processarAtalhosDeHorario(RotasProximasRequest request) {
        if (request.getHorario() != null && request.getHorario() != FiltroHorarioRota.PERSONALIZADO) {
            OffsetDateTime agora = OffsetDateTime.now(ZoneId.of("America/Sao_Paulo"));
            request.setHorarioInicio(agora);
            
            if (request.getHorario() == FiltroHorarioRota.AGORA) {
                request.setHorarioFim(agora.plusHours(2));
            } else if (request.getHorario() == FiltroHorarioRota.PROXIMAS_HORAS) {
                request.setHorarioFim(agora.plusHours(12)); 
            }
        }
    }

    private boolean filtrarPorVisibilidade(Rota rota, Usuaria usuariaLogada) {
        if (rota.getUsuaria() != null && rota.getUsuaria().getId().equals(usuariaLogada.getId())) {
            return true;
        }

        return switch (rota.getVisibilidade()) {
            case ABERTA -> true;
            case RESTRITA -> possuiConexaoComCriadora(rota, usuariaLogada);
            case PRIVADA -> possuiConvite(rota, usuariaLogada);
        };
    }

    private boolean possuiConexaoComCriadora(Rota rota, Usuaria usuariaLogada) {
        if (rota.getUsuaria() == null || usuariaLogada == null) return false;
        return conexaoRepository.existeConexaoAtiva(rota.getUsuaria().getId(), usuariaLogada.getId());
    }

    private boolean possuiConvite(Rota rota, Usuaria usuariaLogada) {
        if (rota.getConvites() == null) return false;
        return rota.getConvites().stream()
                .anyMatch(convite ->
                        convite.getConvidada() != null &&
                                convite.getConvidada().getId().equals(usuariaLogada.getId())
                );
    }

    private static final List<String> TERMOS_GENERICOS = List.of(
            "av", "av.", "avenida", "r", "r.", "rua", "trav", "trav.", "travessa",
            "rod", "rod.", "rodovia", "est", "est.", "estrada", "al", "al.", "alameda",
            "pca", "pça", "praça"
    );

    private boolean filtrarPorBuscaTextual(Rota rota, String busca) {
        if (busca == null || busca.isBlank()) return true;
        String termo = normalizar(busca.strip());
        if (TERMOS_GENERICOS.contains(termo)) return true;
        List<String> tokens = List.of(termo.split("\\s+"));
        boolean temTokenSignificativo = tokens.stream().anyMatch(t -> t.length() >= 3);
        if (!temTokenSignificativo) return true;
        List<String> camposDaRota = extrairCampos(rota);
        return camposDaRota.stream().anyMatch(campo -> contemTokens(campo, tokens));
    }

    private List<String> extrairCampos(Rota rota) {
        List<String> campos = new java.util.ArrayList<>();
        if (rota.getNome() != null)        campos.add(normalizar(rota.getNome()));
        if (rota.getNomeOrigem() != null)  campos.add(normalizar(rota.getNomeOrigem()));
        if (rota.getNomeDestino() != null) campos.add(normalizar(rota.getNomeDestino()));
        if (rota.getPontoEncontro() != null) {
            PontoEncontro ponto = rota.getPontoEncontro();
            if (ponto.getNomeLocal() != null) campos.add(normalizar(ponto.getNomeLocal()));
            if (ponto.getEndereco() != null) {
                Endereco e = ponto.getEndereco();
                if (e.getLogradouro() != null) campos.add(normalizar(e.getLogradouro()));
                if (e.getBairro() != null)     campos.add(normalizar(e.getBairro()));
                if (e.getCidade() != null)     campos.add(normalizar(e.getCidade()));
                if (e.getEstado() != null)     campos.add(normalizar(e.getEstado()));
                if (e.getCep() != null)        campos.add(normalizar(e.getCep()));
            }
        }
        return campos;
    }

    private boolean contemTokens(String campoNormalizado, List<String> tokens) {
        return tokens.stream().filter(t -> t.length() >= 3).allMatch(campoNormalizado::contains);
    }

    private String normalizar(String texto) {
        if (texto == null) return "";
        String s = texto.toLowerCase();
        s = java.text.Normalizer.normalize(s, java.text.Normalizer.Form.NFD);
        s = s.replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
        s = s.replaceAll("[^a-z0-9\\s]", " ").replaceAll("\\s+", " ").strip();
        return s;
    }

    private boolean filtrarPorHorario(Rota rota, RotasProximasRequest request) {
        if (rota.getHorarioPartida() == null) return true;
        if (request.getHorarioInicio() != null && rota.getHorarioPartida().isBefore(request.getHorarioInicio())) return false;
        if (request.getHorarioFim() != null && rota.getHorarioPartida().isAfter(request.getHorarioFim())) return false;
        return true;
    }

    private boolean filtrarPorVisibilidadeSolicitada(Rota rota, VisibilidadeRota visibilidade) {
        if (visibilidade == null) return true;
        return rota.getVisibilidade() == visibilidade;
    }

    private boolean filtrarPorDistanciaMaxima(RotaProximaDTO dto, Double distanciaMaxima) {
        if (distanciaMaxima == null) return true;
        return dto.distanciaAteRota() != null && dto.distanciaAteRota() <= distanciaMaxima;
    }

    private RotaProximaDTO toDTO(Rota rota, BigDecimal userLat, BigDecimal userLon) {
        double distanciaAteRota = calcularDistanciaAteRota(rota, userLat, userLon);
        int numParticipantes = 0;
        if (rota.getParticipacoes() != null) {
            numParticipantes = (int) rota.getParticipacoes().stream()
                    .filter(p -> p.getStatus() == StatusParticipacao.NO_ROTA).count();
        }

        return new RotaProximaDTO(
                rota.getId(), rota.getNome(), resolverNomePontoOrigem(rota),
                resolverNomePontoEncontro(rota.getPontoEncontro()), resolverNomePontoDestino(rota),
                rota.getNomeOrigem(), rota.getNomeDestino(), rota.getHorarioPartida(),
                rota.getTempoEstimado(), rota.getDistanciaEstimada(), distanciaAteRota,
                numParticipantes, rota.getVisibilidade(), rota.getStatus()
        );
    }

    private double calcularDistanciaAteRota(Rota rota, BigDecimal userLat, BigDecimal userLon) {
        BigDecimal refLat = rota.getOrigemLatitude();
        BigDecimal refLon = rota.getOrigemLongitude();
        if (rota.getPontoEncontro() != null && rota.getPontoEncontro().getLatitude() != null && rota.getPontoEncontro().getLongitude() != null) {
            refLat = rota.getPontoEncontro().getLatitude();
            refLon = rota.getPontoEncontro().getLongitude();
        }
        return rotaService.calcularDistanciaKm(userLat.doubleValue(), userLon.doubleValue(), refLat.doubleValue(), refLon.doubleValue());
    }

    private String resolverNomePontoEncontro(PontoEncontro ponto) {
        if (ponto == null) return null;
        if (ponto.getNomeLocal() != null && !ponto.getNomeLocal().isBlank()) return ponto.getNomeLocal();
        return resolverNomeEndereco(ponto.getEndereco());
    }

    private String resolverNomePontoOrigem(Rota rota) {
        if (rota.getOrigemLatitude() == null || rota.getOrigemLongitude() == null) return null;
        return String.format("%.4f, %.4f", rota.getOrigemLatitude(), rota.getOrigemLongitude());
    }

    private String resolverNomePontoDestino(Rota rota) {
        if (rota.getDestinoLatitude() == null || rota.getDestinoLongitude() == null) return null;
        return String.format("%.4f, %.4f", rota.getDestinoLatitude(), rota.getDestinoLongitude());
    }

    private String resolverNomeEndereco(Endereco endereco) {
        if (endereco == null) return null;
        StringBuilder sb = new StringBuilder();
        if (endereco.getLogradouro() != null) sb.append(endereco.getLogradouro());
        if (endereco.getNumero() != null) sb.append(", ").append(endereco.getNumero());
        if (endereco.getBairro() != null) sb.append(" - ").append(endereco.getBairro());
        if (endereco.getCidade() != null) sb.append(", ").append(endereco.getCidade());
        return sb.isEmpty() ? null : sb.toString();
    }

    private void ordenar(List<RotaProximaDTO> itens, OrdenacaoRota ordenacao) {
        Comparator<RotaProximaDTO> comparator = switch (Objects.requireNonNullElse(ordenacao, OrdenacaoRota.DISTANCIA)) {
            case DISTANCIA -> Comparator.comparingDouble(dto -> Objects.requireNonNullElse(dto.distanciaAteRota(), Double.MAX_VALUE));
            case HORARIO -> Comparator.comparing(RotaProximaDTO::horarioPartida, Comparator.nullsLast(Comparator.naturalOrder()));
            case PARTICIPANTES -> Comparator.comparingInt((RotaProximaDTO dto) -> Objects.requireNonNullElse(dto.numeroParticipantes(), 0)).reversed();
        };
        itens.sort(comparator);
    }

    private void validarParametrosDeEntrada(RotasProximasRequest request) {
        if (request.getRaio().doubleValue() > 50000) {
            throw new RegraNegocioException("Raio máximo permitido é 50 km");
        }
        
        double lat = request.getLatitude().doubleValue();
        if (lat < -90 || lat > 90) {
            throw new RegraNegocioException("Latitude deve estar entre -90 e 90");
        }
        
        double lon = request.getLongitude().doubleValue();
        if (lon < -180 || lon > 180) {
            throw new RegraNegocioException("Longitude deve estar entre -180 e 180");
        }
    }
}