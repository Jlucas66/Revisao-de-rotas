package br.com.together.service;

import br.com.together.client.NominatimClient;
import br.com.together.dto.*;
import br.com.together.exception.RegraNegocioException;
import br.com.together.model.*;
import br.com.together.repository.*;
import br.com.together.request.CriarRelatoRequest;
import br.com.together.request.FiltroRelatoNearbyRequest;
import br.com.together.request.InteracaoRelatoRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static br.com.together.service.MapaService.METROS_POR_GRAU;
import static br.com.together.service.MapaService.RAIO_MAXIMO_METROS;

@Service
public class RelatoService {

    private static final Logger log = LoggerFactory.getLogger(RelatoService.class);

    private static final int LIMITE_RELATOS = 5;
    private static final int JANELA_HORAS = 2;

    @Autowired
    private RelatoRepository relatoRepository;

    @Autowired
    private NominatimClient nominatimClient;

    @Autowired
    private EnderecoRepository enderecoRepository;

    @Autowired
    private MapaService mapaService;

    @Autowired
    private InteracaoRelatoRepository interacaoRelatoRepository;

    public static NivelRiscoEnum calcularRisco(TipoRelatoEnum tipo) {
        return switch (tipo) {
            case FEMINICIDIO -> NivelRiscoEnum.CRITICO;
            case ASSALTO, ASSEDIO -> NivelRiscoEnum.ALTO;
            case ILUMINACAO_PRECARIA -> NivelRiscoEnum.MEDIO;
        };
    }

    @Transactional
    public RelatoCriadoDTO criarRelato(CriarRelatoRequest request, Usuaria usuaria) {
        log.info("Tentativa de criação de relato | usuaria={} | tipo={}", usuaria.getId(), request.getTipo());

        OffsetDateTime agora = OffsetDateTime.now(ZoneId.of("America/Sao_Paulo"));
        OffsetDateTime janela = agora.minusHours(JANELA_HORAS);

        long recentesCount = relatoRepository.contarRelatosRecentes(usuaria, janela);
        if (recentesCount >= LIMITE_RELATOS) {
            log.warn("Rate limit atingido | usuaria={} | relatos nas últimas {}h: {}",
                    usuaria.getId(), JANELA_HORAS, recentesCount);
            throw new RegraNegocioException("Limite de relatos atingido. Tente novamente mais tarde");
        }

        NominatimClient.NominatimResponse response =
                nominatimClient.reverseGeocode(
                        request.getLatitude().doubleValue(),
                        request.getLongitude().doubleValue()
                );

        NominatimClient.NominatimResponse.Address address = response.address();

        Endereco endereco = new Endereco();
        endereco.setLogradouro(address.road());
        endereco.setNumero(address.houseNumber());
        endereco.setBairro(address.suburb());
        endereco.setCidade(address.cidadeResolvida());
        endereco.setEstado(address.state());
        endereco.setPais(address.country());
        endereco.setCep(address.postcode());
        enderecoRepository.save(endereco);

        Relato relato = new Relato();
        relato.setDescricao(request.getDescricao());
        relato.setLatitude(request.getLatitude());
        relato.setLongitude(request.getLongitude());
        relato.setHorarioOcorrido(request.getHorarioOcorrido());
        relato.setTipo(request.getTipo());
        relato.setNivelRisco(calcularRisco(request.getTipo()));
        relato.setUsuaria(usuaria);
        relato.setEndereco(endereco);
        relato.setStatus(StatusRelatoEnum.ATIVO);

        Relato salvo = relatoRepository.save(relato);

        log.info("Relato criado com sucesso | id={} | usuaria={}", salvo.getId(), usuaria.getId());

        return new RelatoCriadoDTO(salvo.getId(), "Relato criado com sucesso.");
    }

    @Transactional(readOnly = true)
    public PaginacaoDTO<RelatoDTO> listarTodosRelatos(int pagina, int tamanho) {
        Pageable pageable = PageRequest.of(pagina, tamanho, Sort.by(Sort.Direction.DESC, "horarioEnvio"));
        Page<Relato> page = relatoRepository.findAll(pageable);
        return new PaginacaoDTO<>(
                page.getContent().stream().map(RelatoDTO::new).toList(),
                page.getNumber(), page.getTotalPages(),
                page.getTotalElements(), page.getSize(), page.isLast()
        );
    }

    @Transactional(readOnly = true)
    public PaginacaoDTO<RelatoDTO> listarRelatosDaUsuaria(Usuaria usuaria, int pagina, int tamanho) {
        Pageable pageable = PageRequest.of(pagina, tamanho, Sort.by(Sort.Direction.DESC, "horarioEnvio"));
        Page<Relato> page = relatoRepository.findByUsuaria(usuaria, pageable);
        return new PaginacaoDTO<>(
                page.getContent().stream().map(RelatoDTO::new).toList(),
                page.getNumber(), page.getTotalPages(),
                page.getTotalElements(), page.getSize(), page.isLast()
        );
    }

    @Transactional(readOnly = true)
    public RelatoDTO buscarRelatoPorId(String relatoId) {
        Relato relato = relatoRepository.findById(relatoId)
                .orElseThrow(() -> new RuntimeException("Relato não encontrado."));
        return new RelatoDTO(relato);
    }

    @Transactional(readOnly = true)
    public PaginacaoDTO<RelatoDTO> buscarRelatosPorRaio(
            BigDecimal latitudeMin, BigDecimal latitudeMax,
            BigDecimal longitudeMin, BigDecimal longitudeMax,
            int pagina, int tamanho
    ) {
        Pageable pageable = PageRequest.of(pagina, tamanho, Sort.by(Sort.Direction.DESC, "horarioEnvio"));
        Page<Relato> page = relatoRepository.findByLatitudeBetweenAndLongitudeBetween(
                latitudeMin, latitudeMax, longitudeMin, longitudeMax, pageable
        );
        return new PaginacaoDTO<>(
                page.getContent().stream().map(RelatoDTO::new).toList(),
                page.getNumber(), page.getTotalPages(),
                page.getTotalElements(), page.getSize(), page.isLast()
        );
    }

    @Transactional
    public void deletarRelato(String relatoId, Usuaria usuaria) {
        Relato relato = relatoRepository.findById(relatoId)
                .orElseThrow(() -> new RuntimeException("Relato não encontrado."));
        if (!relato.getUsuaria().getId().equals(usuaria.getId())) {
            throw new RuntimeException("Você não pode deletar esse relato.");
        }
        relatoRepository.delete(relato);
    }

    @Transactional(readOnly = true)
    public List<RelatoNearbyDTO> buscarProximos(FiltroRelatoNearbyRequest filtro) {
        if (filtro.getRaioMetros() > RAIO_MAXIMO_METROS) {
            throw new IllegalArgumentException(
                    "Raio máximo permitido é " + (int) (RAIO_MAXIMO_METROS / 1000) + " km"
            );
        }

        double lat = filtro.getLatitude().doubleValue();
        double lon = filtro.getLongitude().doubleValue();

        double deltaLat = filtro.getRaioMetros() / METROS_POR_GRAU;
        double deltaLon = filtro.getRaioMetros() / (METROS_POR_GRAU * Math.cos(Math.toRadians(lat)));

        String tipoStr = filtro.getTipo() != null ? filtro.getTipo().name() : null;

        List<Relato> candidatos = relatoRepository.buscarPorBoundingBox(
                BigDecimal.valueOf(lat - deltaLat), BigDecimal.valueOf(lat + deltaLat),
                BigDecimal.valueOf(lon - deltaLon), BigDecimal.valueOf(lon + deltaLon),
                tipoStr,
                filtro.getPeriodo()
        );

        List<String> relatoIds = candidatos.stream().map(Relato::getId).toList();
        Map<String, Long> confirmacoesMap = new HashMap<>();
        Map<String, Long> denunciasMap = new HashMap<>();
        
        if (!relatoIds.isEmpty()) {
            List<Object[]> contagens = interacaoRelatoRepository.contarInteracoesEmLote(relatoIds);
            for (Object[] linha : contagens) {
                String id = (String) linha[0];
                TipoInteracaoEnum tipoInteracao = (TipoInteracaoEnum) linha[1];
                Long count = (Long) linha[2];
                if (tipoInteracao == TipoInteracaoEnum.CONFIRMACAO) confirmacoesMap.put(id, count);
                else if (tipoInteracao == TipoInteracaoEnum.DENUNCIA) denunciasMap.put(id, count);
            }
        }

        return candidatos.stream()
                .map(r -> {
                    double dist = distanciaMetros(
                            lat, lon,
                            r.getLatitude().doubleValue(),
                            r.getLongitude().doubleValue()
                    );
                    boolean isAntigo = calcularPeso(r) == 0.0;
                    long confirmacoes = confirmacoesMap.getOrDefault(r.getId(), 0L);
                    long denuncias = denunciasMap.getOrDefault(r.getId(), 0L);
                    NivelConfiancaEnum nivel = calcularNivelConfianca(confirmacoes, denuncias);
                    return new RelatoNearbyDTO(r, dist, isAntigo, confirmacoes, denuncias, nivel);
                })
                .filter(r -> r.distanciaMetros() <= filtro.getRaioMetros())
                .sorted(comparadorOrdenacao(filtro.getOrdenacao()))
                .toList();
    }

    @Transactional(readOnly = true)
    public RelatoDetalheDTO buscarDetalhe(String relatoId) {
        Relato relato = relatoRepository.findById(relatoId)
                .orElseThrow(() -> new RegraNegocioException("Relato não encontrado."));
        
        boolean isAntigo = calcularPeso(relato) == 0.0;
        long confirmacoes = interacaoRelatoRepository.countByRelatoIdAndTipoInteracao(relatoId, TipoInteracaoEnum.CONFIRMACAO);
        long denuncias = interacaoRelatoRepository.countByRelatoIdAndTipoInteracao(relatoId, TipoInteracaoEnum.DENUNCIA);
        NivelConfiancaEnum nivelConfianca = calcularNivelConfianca(confirmacoes, denuncias);

        return new RelatoDetalheDTO(relato, isAntigo, confirmacoes, denuncias, nivelConfianca);
    }

    @Transactional
    public ReacaoRelatoRespostaDTO registrarInteracao(String relatoId, InteracaoRelatoRequest request, Usuaria usuaria) {
        log.info("Tentativa de reação ao relato - relatoId: {}, tipo: {}, usuariaId: {}", relatoId, request.tipoInteracao(), usuaria.getId());
        
        Relato relato = relatoRepository.findById(relatoId)
                .orElseThrow(() -> {
                    log.warn("Relato não encontrado para reação - relatoId: {}", relatoId);
                    return new RegraNegocioException("Relato não encontrado.");
                });

        if (relato.getUsuaria().getId().equals(usuaria.getId())) {
            log.warn("Tentativa de auto-reação bloqueada - relatoId: {}, usuariaId: {}", relatoId, usuaria.getId());
            throw new RegraNegocioException("Você não pode avaliar o seu próprio relato.");
        }

        Optional<InteracaoRelato> interacaoExistente = interacaoRelatoRepository.findByRelatoIdAndUsuariaId(relatoId, usuaria.getId());

        if (interacaoExistente.isPresent()) {
            InteracaoRelato interacao = interacaoExistente.get();
            if (interacao.getTipoInteracao() == request.tipoInteracao()) {
                // Idempotente: retorna resposta sem salvar
                log.info("Reação duplicada - retornando resposta sem salvar - relatoId: {}, tipo: {}, usuariaId: {}", relatoId, request.tipoInteracao(), usuaria.getId());
                long confirmacoes = interacaoRelatoRepository.countByRelatoIdAndTipoInteracao(relatoId, TipoInteracaoEnum.CONFIRMACAO);
                long denuncias = interacaoRelatoRepository.countByRelatoIdAndTipoInteracao(relatoId, TipoInteracaoEnum.DENUNCIA);
                NivelConfiancaEnum nivel = calcularNivelConfianca(confirmacoes, denuncias);
                return new ReacaoRelatoRespostaDTO(relatoId, confirmacoes, denuncias, nivel);
            }
            
            log.info("Mudança de voto registrada - relatoId: {}, tipo anterior: {}, tipo novo: {}, usuariaId: {}", relatoId, interacao.getTipoInteracao(), request.tipoInteracao(), usuaria.getId());
            interacao.setTipoInteracao(request.tipoInteracao());
            interacao.setMotivo(request.motivo());
            interacao.setDataInteracao(OffsetDateTime.now(ZoneId.of("America/Sao_Paulo")));
            interacaoRelatoRepository.save(interacao);
        } else {
            log.info("Registrando nova reação - relatoId: {}, tipo: {}, usuariaId: {}", relatoId, request.tipoInteracao(), usuaria.getId());
            InteracaoRelato novaInteracao = new InteracaoRelato();
            novaInteracao.setRelato(relato);
            novaInteracao.setUsuaria(usuaria);
            novaInteracao.setTipoInteracao(request.tipoInteracao());
            novaInteracao.setMotivo(request.motivo());
            interacaoRelatoRepository.save(novaInteracao);
        }
        
        long confirmacoes = interacaoRelatoRepository.countByRelatoIdAndTipoInteracao(relatoId, TipoInteracaoEnum.CONFIRMACAO);
        long denuncias = interacaoRelatoRepository.countByRelatoIdAndTipoInteracao(relatoId, TipoInteracaoEnum.DENUNCIA);
        NivelConfiancaEnum nivel = calcularNivelConfianca(confirmacoes, denuncias);
        log.info("Reação registrada com sucesso - relatoId: {}, confirmacoes: {}, denuncias: {}, nivel: {}", relatoId, confirmacoes, denuncias, nivel);
        return new ReacaoRelatoRespostaDTO(relatoId, confirmacoes, denuncias, nivel);
    }

    // Lógica da Task UC50: Listar Ocorrências (Listagem limpa com paginação)
    @Transactional(readOnly = true)
    public PaginacaoDTO<RelatoListagemDTO> listarOcorrenciasProximas(
            double latitude, double longitude, double raioMetros,
            TipoRelatoEnum tipo, OrdenacaoRelatoEnum ordenacao, int page, int size) {

        if (raioMetros > RAIO_MAXIMO_METROS) {
            throw new RegraNegocioException("Raio máximo permitido é " + (int) (RAIO_MAXIMO_METROS / 1000) + " km");
        }

        double deltaLat = raioMetros / METROS_POR_GRAU;
        double deltaLon = raioMetros / (METROS_POR_GRAU * Math.cos(Math.toRadians(latitude)));
        String tipoStr = tipo != null ? tipo.name() : null;

        List<Relato> candidatos = relatoRepository.buscarPorBoundingBox(
                BigDecimal.valueOf(latitude - deltaLat), BigDecimal.valueOf(latitude + deltaLat),
                BigDecimal.valueOf(longitude - deltaLon), BigDecimal.valueOf(longitude + deltaLon),
                tipoStr, null
        );

        List<String> relatoIds = candidatos.stream().map(Relato::getId).toList();
        Map<String, Long> confirmacoesMap = new HashMap<>();
        Map<String, Long> denunciasMap = new HashMap<>();
        
        if (!relatoIds.isEmpty()) {
            List<Object[]> contagens = interacaoRelatoRepository.contarInteracoesEmLote(relatoIds);
            for (Object[] linha : contagens) {
                String id = (String) linha[0];
                TipoInteracaoEnum tipoInteracao = (TipoInteracaoEnum) linha[1];
                Long count = (Long) linha[2];
                if (tipoInteracao == TipoInteracaoEnum.CONFIRMACAO) confirmacoesMap.put(id, count);
                else if (tipoInteracao == TipoInteracaoEnum.DENUNCIA) denunciasMap.put(id, count);
            }
        }

        List<RelatoNearbyDTO> filtrados = candidatos.stream()
                .filter(r -> r.getStatus() == null || r.getStatus() == StatusRelatoEnum.ATIVO)
                .map(r -> {
                    double dist = distanciaMetros(latitude, longitude, r.getLatitude().doubleValue(), r.getLongitude().doubleValue());
                    boolean isAntigo = calcularPeso(r) == 0.0;
                    long confirmacoes = confirmacoesMap.getOrDefault(r.getId(), 0L);
                    long denuncias = denunciasMap.getOrDefault(r.getId(), 0L);
                    NivelConfiancaEnum nivel = calcularNivelConfianca(confirmacoes, denuncias);
                    return new RelatoNearbyDTO(r, dist, isAntigo, confirmacoes, denuncias, nivel);
                })
                .filter(r -> r.distanciaMetros() <= raioMetros)
                .sorted(comparadorOrdenacao(ordenacao))
                .toList();

        if (filtrados.isEmpty()) {
            throw new RegraNegocioException("Nenhum relato encontrado na sua região.");
        }

        int totalElements = filtrados.size();
        int totalPages = (int) Math.ceil((double) totalElements / size);
        
        if (page >= totalPages) {
            return new PaginacaoDTO<>(List.of(), page, totalPages, (long) totalElements, size, true);
        }

        int start = page * size;
        int end = Math.min(start + size, totalElements);
        List<RelatoNearbyDTO> pageContent = filtrados.subList(start, end);

        List<RelatoListagemDTO> result = pageContent.stream().map(dto -> {
            double distanciaKm = arredondarKm(dto.distanciaMetros() / 1000.0);
            return new RelatoListagemDTO(
                    dto.id(), dto.tipo(), dto.descricao(), dto.horarioOcorrido(), dto.horarioEnvio(),
                    distanciaKm,
                    dto.quantidadeConfirmacoes(),
                    dto.quantidadeDenuncias(),
                    dto.latitude(), dto.longitude()
            );
        }).toList();

        boolean isLast = page >= totalPages - 1;
        return new PaginacaoDTO<>(result, page, totalPages, (long) totalElements, size, isLast);
    }

    private double arredondarKm(double valor) {
        return BigDecimal.valueOf(valor)
                .setScale(1, RoundingMode.HALF_UP)
                .doubleValue();
    }

    private double calcularPeso(Relato relato) {
        long horasPassadas = java.time.temporal.ChronoUnit.HOURS.between(
                relato.getHorarioOcorrido(),
                OffsetDateTime.now(ZoneId.of("America/Sao_Paulo"))
        );
        long horasMaximas = switch (relato.getNivelRisco()) {
            case CRITICO -> 30 * 24L;
            case ALTO    -> 15 * 24L;
            case MEDIO   -> 10 * 24L;
            case BAIXO   ->  3 * 24L;
        };
        double pesoTempo = Math.max(0.0, 1.0 - ((double) horasPassadas / horasMaximas));
        double multiplicador = switch (relato.getNivelRisco()) {
            case CRITICO -> 1.0;
            case ALTO    -> 0.8;
            case MEDIO   -> 0.6;
            case BAIXO   -> 0.4;
        };
        return pesoTempo * multiplicador;
    }

    private Comparator<RelatoNearbyDTO> comparadorOrdenacao(OrdenacaoRelatoEnum ordenacao) {
        return switch (ordenacao) {
            case DATE -> Comparator.comparing(RelatoNearbyDTO::horarioOcorrido).reversed();
            case GRAVITY -> Comparator.comparing(RelatoNearbyDTO::nivelRisco).reversed();
        };
    }

    private NivelConfiancaEnum calcularNivelConfianca(long confirmacoes, long denuncias) {
        if (confirmacoes + denuncias == 0) {
            return NivelConfiancaEnum.MEDIO;
        }
        double percentual = ((double)(confirmacoes - denuncias) / (confirmacoes + denuncias)) * 100;
        if (percentual >= 70) {
            return NivelConfiancaEnum.ALTO;
        } else if (percentual >= 30) {
            return NivelConfiancaEnum.MEDIO;
        } else if (percentual >= -30) {
            return NivelConfiancaEnum.BAIXO;
        } else {
            return NivelConfiancaEnum.CRITICO;
        }
    }

    private double distanciaMetros(double lat1, double lon1, double lat2, double lon2) {
        return mapaService.distanciaMetros(lat1, lon1, lat2, lon2);
    }
}