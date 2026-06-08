package br.com.together.service.rota;

import br.com.together.dto.PaginacaoDTO;
import br.com.together.dto.RotaProximaDTO;
import br.com.together.exception.RegraNegocioException;
import br.com.together.model.*;
import br.com.together.repository.ConexaoRepository;
import br.com.together.repository.RotaRepository;
import br.com.together.request.RotasProximasRequest;
import br.com.together.service.RotaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VisualizarRotasProximasServiceTest {

    @InjectMocks
    private VisualizarRotasProximasService visualizarRotasProximasService;

    @Mock private RotaRepository rotaRepository;
    @Mock private RotaService rotaService;
    @Mock private ConexaoRepository conexaoRepository;

    private Usuaria usuariaLogada;
    private Usuaria outraUsuaria;
    private RotasProximasRequest requestPadrao;

    @BeforeEach
    void setUp() {
        usuariaLogada = new Usuaria();
        usuariaLogada.setId("user-logada");

        outraUsuaria = new Usuaria();
        outraUsuaria.setId("user-outra");

        requestPadrao = new RotasProximasRequest();
        requestPadrao.setLatitude(BigDecimal.valueOf(-8.05));
        requestPadrao.setLongitude(BigDecimal.valueOf(-34.88));
        requestPadrao.setRaio(BigDecimal.valueOf(5000.0));
        requestPadrao.setPage(0);
        requestPadrao.setSize(20);
    }

    private Rota criarRotaMock(String id, VisibilidadeRota visibilidade, StatusRota status, OffsetDateTime horario) {
        Rota rota = new Rota();
        rota.setId(id);
        rota.setVisibilidade(visibilidade);
        rota.setStatus(status);
        rota.setHorarioPartida(horario);
        rota.setUsuaria(outraUsuaria);
        rota.setOrigemLatitude(BigDecimal.valueOf(-8.051));
        rota.setOrigemLongitude(BigDecimal.valueOf(-34.881));
        rota.setParticipacoes(new ArrayList<>());
        rota.setConvites(new ArrayList<>());
        return rota;
    }

    @Test
    void buscarRotasProximas_quandoNenhumResultado_lancaExcecao() {
        when(rotaService.obterUsuariaLogada()).thenReturn(usuariaLogada);
        when(rotaRepository.buscarRotasProximasComBuscaInteligente(anyDouble(), anyDouble(), anyDouble(), any(), any()))
                .thenReturn(List.of());

        RegraNegocioException exception = assertThrows(RegraNegocioException.class, () ->
                visualizarRotasProximasService.buscarRotasProximas(requestPadrao)
        );

        assertEquals("Nenhuma rota encontrada para os filtros selecionados", exception.getMessage());
    }

    @Test
    void buscarRotasProximas_filtroHorarioAgora() {
        requestPadrao.setHorario(FiltroHorarioRota.AGORA);
        
        OffsetDateTime agora = OffsetDateTime.now(ZoneId.of("America/Sao_Paulo"));
        Rota rotaAgora = criarRotaMock("rota1", VisibilidadeRota.ABERTA, StatusRota.CRIADA, agora.plusHours(1));
        Rota rotaTarde = criarRotaMock("rota2", VisibilidadeRota.ABERTA, StatusRota.CRIADA, agora.plusHours(5));

        when(rotaService.obterUsuariaLogada()).thenReturn(usuariaLogada);
        when(rotaRepository.buscarRotasProximasComBuscaInteligente(anyDouble(), anyDouble(), anyDouble(), any(), any()))
                .thenReturn(List.of(rotaAgora, rotaTarde));
        when(rotaService.calcularDistanciaKm(anyDouble(), anyDouble(), anyDouble(), anyDouble())).thenReturn(1.0);

        PaginacaoDTO<RotaProximaDTO> resultado = visualizarRotasProximasService.buscarRotasProximas(requestPadrao);

        assertEquals(1, resultado.getConteudo().size());
        assertEquals("rota1", resultado.getConteudo().get(0).id());
    }

    @Test
    void buscarRotasProximas_filtroHorarioProximasHoras() {
        requestPadrao.setHorario(FiltroHorarioRota.PROXIMAS_HORAS);
        OffsetDateTime agora = OffsetDateTime.now(ZoneId.of("America/Sao_Paulo"));
        
        // Limite é 12 horas para PROXIMAS_HORAS
        Rota rotaDaquiA10Horas = criarRotaMock("rota10h", VisibilidadeRota.ABERTA, StatusRota.CRIADA, agora.plusHours(10));
        Rota rotaDaquiA15Horas = criarRotaMock("rota15h", VisibilidadeRota.ABERTA, StatusRota.CRIADA, agora.plusHours(15)); 

        when(rotaService.obterUsuariaLogada()).thenReturn(usuariaLogada);
        when(rotaRepository.buscarRotasProximasComBuscaInteligente(anyDouble(), anyDouble(), anyDouble(), any(), any()))
                .thenReturn(List.of(rotaDaquiA10Horas, rotaDaquiA15Horas));
        when(rotaService.calcularDistanciaKm(anyDouble(), anyDouble(), anyDouble(), anyDouble())).thenReturn(1.0);

        PaginacaoDTO<RotaProximaDTO> resultado = visualizarRotasProximasService.buscarRotasProximas(requestPadrao);

        // Apenas rota10h está dentro do intervalo de 12h
        assertEquals(1, resultado.getConteudo().size());
        assertEquals("rota10h", resultado.getConteudo().get(0).id());
    }

    @Test
    void buscarRotasProximas_filtroHorarioPersonalizado() {
        requestPadrao.setHorario(FiltroHorarioRota.PERSONALIZADO);
        OffsetDateTime inicio = OffsetDateTime.now(ZoneId.of("America/Sao_Paulo")).plusDays(1);
        OffsetDateTime fim = inicio.plusDays(2);
        requestPadrao.setHorarioInicio(inicio);
        requestPadrao.setHorarioFim(fim);

        Rota rotaDentro = criarRotaMock("rotaDentro", VisibilidadeRota.ABERTA, StatusRota.CRIADA, inicio.plusHours(5));
        Rota rotaFora = criarRotaMock("rotaFora", VisibilidadeRota.ABERTA, StatusRota.CRIADA, fim.plusDays(1));

        when(rotaService.obterUsuariaLogada()).thenReturn(usuariaLogada);
        when(rotaRepository.buscarRotasProximasComBuscaInteligente(anyDouble(), anyDouble(), anyDouble(), any(), any()))
                .thenReturn(List.of(rotaDentro, rotaFora));
        when(rotaService.calcularDistanciaKm(anyDouble(), anyDouble(), anyDouble(), anyDouble())).thenReturn(1.0);

        PaginacaoDTO<RotaProximaDTO> resultado = visualizarRotasProximasService.buscarRotasProximas(requestPadrao);

        assertEquals(1, resultado.getConteudo().size());
        assertEquals("rotaDentro", resultado.getConteudo().get(0).id());
    }

    @Test
    void buscarRotasProximas_filtroPorDistanciaMaxima() {
        requestPadrao.setDistanciaMaxima(2500.0);
        OffsetDateTime hora = OffsetDateTime.now(ZoneId.of("America/Sao_Paulo")).plusHours(1);

        Rota rotaPerto = criarRotaMock("perto", VisibilidadeRota.ABERTA, StatusRota.CRIADA, hora);
        rotaPerto.setOrigemLatitude(BigDecimal.valueOf(-8.050));
        Rota rotaLonge = criarRotaMock("longe", VisibilidadeRota.ABERTA, StatusRota.CRIADA, hora);
        rotaLonge.setOrigemLatitude(BigDecimal.valueOf(-8.000));

        when(rotaService.obterUsuariaLogada()).thenReturn(usuariaLogada);
        when(rotaRepository.buscarRotasProximasComBuscaInteligente(anyDouble(), anyDouble(), anyDouble(), any(), any()))
                .thenReturn(List.of(rotaPerto, rotaLonge));
        
        when(rotaService.calcularDistanciaKm(anyDouble(), anyDouble(), eq(-8.050), anyDouble())).thenReturn(2000.0);
        when(rotaService.calcularDistanciaKm(anyDouble(), anyDouble(), eq(-8.000), anyDouble())).thenReturn(3000.0);

        PaginacaoDTO<RotaProximaDTO> resultado = visualizarRotasProximasService.buscarRotasProximas(requestPadrao);

        assertEquals(1, resultado.getConteudo().size());
        assertEquals("perto", resultado.getConteudo().get(0).id());
    }

    @Test
    void buscarRotasProximas_filtroPorVisibilidadeAberta() {
        requestPadrao.setVisibilidade(VisibilidadeRota.ABERTA);
        OffsetDateTime hora = OffsetDateTime.now(ZoneId.of("America/Sao_Paulo")).plusHours(1);

        Rota rotaAberta = criarRotaMock("aberta", VisibilidadeRota.ABERTA, StatusRota.CRIADA, hora);
        Rota rotaRestrita = criarRotaMock("restrita", VisibilidadeRota.RESTRITA, StatusRota.CRIADA, hora);
        rotaRestrita.setUsuaria(usuariaLogada);

        when(rotaService.obterUsuariaLogada()).thenReturn(usuariaLogada);
        when(rotaRepository.buscarRotasProximasComBuscaInteligente(anyDouble(), anyDouble(), anyDouble(), any(), any()))
                .thenReturn(List.of(rotaAberta, rotaRestrita));
        when(rotaService.calcularDistanciaKm(anyDouble(), anyDouble(), anyDouble(), anyDouble())).thenReturn(1.0);

        PaginacaoDTO<RotaProximaDTO> resultado = visualizarRotasProximasService.buscarRotasProximas(requestPadrao);

        assertEquals(1, resultado.getConteudo().size());
        assertEquals("aberta", resultado.getConteudo().get(0).id());
    }

    @Test
    void buscarRotasProximas_filtroPorVisibilidadeRestrita() {
        requestPadrao.setVisibilidade(VisibilidadeRota.RESTRITA);
        OffsetDateTime hora = OffsetDateTime.now(ZoneId.of("America/Sao_Paulo")).plusHours(1);

        Rota rotaAberta = criarRotaMock("aberta", VisibilidadeRota.ABERTA, StatusRota.CRIADA, hora);
        Rota rotaRestrita = criarRotaMock("restrita", VisibilidadeRota.RESTRITA, StatusRota.CRIADA, hora);
        rotaRestrita.setUsuaria(usuariaLogada); // Permissão por ser criadora

        when(rotaService.obterUsuariaLogada()).thenReturn(usuariaLogada);
        when(rotaRepository.buscarRotasProximasComBuscaInteligente(anyDouble(), anyDouble(), anyDouble(), any(), any()))
                .thenReturn(List.of(rotaAberta, rotaRestrita));
        when(rotaService.calcularDistanciaKm(anyDouble(), anyDouble(), anyDouble(), anyDouble())).thenReturn(1.0);

        PaginacaoDTO<RotaProximaDTO> resultado = visualizarRotasProximasService.buscarRotasProximas(requestPadrao);

        assertEquals(1, resultado.getConteudo().size());
        assertEquals("restrita", resultado.getConteudo().get(0).id());
    }

    @Test
    void buscarRotasProximas_ignoraRotasPrivadasSemAutorizacao() {
        OffsetDateTime amanha = OffsetDateTime.now(ZoneId.of("America/Sao_Paulo")).plusDays(1);
        Rota rotaPrivadaSemConvite = criarRotaMock("rota1", VisibilidadeRota.PRIVADA, StatusRota.CRIADA, amanha);
        
        when(rotaService.obterUsuariaLogada()).thenReturn(usuariaLogada);
        when(rotaRepository.buscarRotasProximasComBuscaInteligente(anyDouble(), anyDouble(), anyDouble(), any(), any()))
                .thenReturn(List.of(rotaPrivadaSemConvite));

        RegraNegocioException exception = assertThrows(RegraNegocioException.class, () ->
                visualizarRotasProximasService.buscarRotasProximas(requestPadrao)
        );
        assertEquals("Nenhuma rota encontrada para os filtros selecionados", exception.getMessage());
    }

    @Test
    void buscarRotasProximas_retornaRotaPrivadaComConvite() {
        OffsetDateTime amanha = OffsetDateTime.now(ZoneId.of("America/Sao_Paulo")).plusDays(1);
        Rota rotaPrivadaComConvite = criarRotaMock("rota2", VisibilidadeRota.PRIVADA, StatusRota.CRIADA, amanha);

        // Simulando a participação populando a lista da entidade
        ConviteRota convite = new ConviteRota();
        convite.setConvidada(usuariaLogada);
        rotaPrivadaComConvite.getConvites().add(convite);

        when(rotaService.obterUsuariaLogada()).thenReturn(usuariaLogada);
        when(rotaRepository.buscarRotasProximasComBuscaInteligente(anyDouble(), anyDouble(), anyDouble(), any(), any()))
                .thenReturn(List.of(rotaPrivadaComConvite));
        when(rotaService.calcularDistanciaKm(anyDouble(), anyDouble(), anyDouble(), anyDouble())).thenReturn(1.0);

        PaginacaoDTO<RotaProximaDTO> resultado = visualizarRotasProximasService.buscarRotasProximas(requestPadrao);

        assertEquals(1, resultado.getConteudo().size());
        assertEquals("rota2", resultado.getConteudo().get(0).id());
    }

    @Test
    void buscarRotasProximas_garanteExclusaoDeRotasCanceladasOuFinalizadas() {
        when(rotaService.obterUsuariaLogada()).thenReturn(usuariaLogada);
        when(rotaRepository.buscarRotasProximasComBuscaInteligente(
                anyDouble(), anyDouble(), anyDouble(), any(),
                eq(List.of("CRIADA", "EM_ANDAMENTO")) 
        )).thenReturn(List.of());

        assertThrows(RegraNegocioException.class, () ->
                visualizarRotasProximasService.buscarRotasProximas(requestPadrao)
        );
    }
    
    @Test
    void buscarRotasProximas_ordenacaoPorDistancia() {
        requestPadrao.setOrdenacao(OrdenacaoRota.DISTANCIA);
        OffsetDateTime hora = OffsetDateTime.now(ZoneId.of("America/Sao_Paulo")).plusHours(1);

        Rota rotaLonge = criarRotaMock("longe", VisibilidadeRota.ABERTA, StatusRota.CRIADA, hora);
        rotaLonge.setOrigemLatitude(BigDecimal.valueOf(-8.000));
        Rota rotaPerto = criarRotaMock("perto", VisibilidadeRota.ABERTA, StatusRota.CRIADA, hora);
        rotaPerto.setOrigemLatitude(BigDecimal.valueOf(-8.050));

        when(rotaService.obterUsuariaLogada()).thenReturn(usuariaLogada);
        when(rotaRepository.buscarRotasProximasComBuscaInteligente(anyDouble(), anyDouble(), anyDouble(), any(), any()))
                .thenReturn(List.of(rotaLonge, rotaPerto));
        
        when(rotaService.calcularDistanciaKm(anyDouble(), anyDouble(), eq(-8.000), anyDouble())).thenReturn(4000.0);
        when(rotaService.calcularDistanciaKm(anyDouble(), anyDouble(), eq(-8.050), anyDouble())).thenReturn(500.0);

        PaginacaoDTO<RotaProximaDTO> resultado = visualizarRotasProximasService.buscarRotasProximas(requestPadrao);

        assertEquals(2, resultado.getConteudo().size());
        assertEquals("perto", resultado.getConteudo().get(0).id());
        assertEquals("longe", resultado.getConteudo().get(1).id());
    }

    @Test
    void buscarRotasProximas_ordenacaoPorHorario() {
        requestPadrao.setOrdenacao(OrdenacaoRota.HORARIO);
        OffsetDateTime horaMaisCedo = OffsetDateTime.now(ZoneId.of("America/Sao_Paulo")).plusHours(1);
        OffsetDateTime horaMaisTarde = horaMaisCedo.plusHours(2);

        Rota rotaTarde = criarRotaMock("tarde", VisibilidadeRota.ABERTA, StatusRota.CRIADA, horaMaisTarde);
        Rota rotaCedo = criarRotaMock("cedo", VisibilidadeRota.ABERTA, StatusRota.CRIADA, horaMaisCedo);

        when(rotaService.obterUsuariaLogada()).thenReturn(usuariaLogada);
        when(rotaRepository.buscarRotasProximasComBuscaInteligente(anyDouble(), anyDouble(), anyDouble(), any(), any()))
                .thenReturn(List.of(rotaTarde, rotaCedo));
        when(rotaService.calcularDistanciaKm(anyDouble(), anyDouble(), anyDouble(), anyDouble())).thenReturn(1.0);

        PaginacaoDTO<RotaProximaDTO> resultado = visualizarRotasProximasService.buscarRotasProximas(requestPadrao);

        assertEquals(2, resultado.getConteudo().size());
        assertEquals("cedo", resultado.getConteudo().get(0).id());
        assertEquals("tarde", resultado.getConteudo().get(1).id());
    }

    @Test
    void buscarRotasProximas_ordenacaoPorParticipantes() {
        requestPadrao.setOrdenacao(OrdenacaoRota.PARTICIPANTES);
        OffsetDateTime hora = OffsetDateTime.now(ZoneId.of("America/Sao_Paulo")).plusHours(1);

        Rota rotaCheia = criarRotaMock("cheia", VisibilidadeRota.ABERTA, StatusRota.CRIADA, hora);
        for(int i = 0; i < 10; i++) {
            ParticipacaoRota p = new ParticipacaoRota();
            p.setStatus(StatusParticipacao.NO_ROTA);
            rotaCheia.getParticipacoes().add(p);
        }
        
        Rota rotaVazia = criarRotaMock("vazia", VisibilidadeRota.ABERTA, StatusRota.CRIADA, hora);
        for(int i = 0; i < 2; i++) {
            ParticipacaoRota p = new ParticipacaoRota();
            p.setStatus(StatusParticipacao.NO_ROTA);
            rotaVazia.getParticipacoes().add(p);
        }

        when(rotaService.obterUsuariaLogada()).thenReturn(usuariaLogada);
        when(rotaRepository.buscarRotasProximasComBuscaInteligente(anyDouble(), anyDouble(), anyDouble(), any(), any()))
                .thenReturn(List.of(rotaVazia, rotaCheia));
        when(rotaService.calcularDistanciaKm(anyDouble(), anyDouble(), anyDouble(), anyDouble())).thenReturn(1.0);

        PaginacaoDTO<RotaProximaDTO> resultado = visualizarRotasProximasService.buscarRotasProximas(requestPadrao);

        assertEquals(2, resultado.getConteudo().size());
        assertEquals("cheia", resultado.getConteudo().get(0).id());
        assertEquals("vazia", resultado.getConteudo().get(1).id());
    }

    @Test
    void buscarRotasProximas_paginacaoCorreta() {
        requestPadrao.setPage(0);
        requestPadrao.setSize(2);
        OffsetDateTime hora = OffsetDateTime.now(ZoneId.of("America/Sao_Paulo")).plusHours(1);

        Rota r1 = criarRotaMock("r1", VisibilidadeRota.ABERTA, StatusRota.CRIADA, hora);
        Rota r2 = criarRotaMock("r2", VisibilidadeRota.ABERTA, StatusRota.CRIADA, hora);
        Rota r3 = criarRotaMock("r3", VisibilidadeRota.ABERTA, StatusRota.CRIADA, hora);

        when(rotaService.obterUsuariaLogada()).thenReturn(usuariaLogada);
        when(rotaRepository.buscarRotasProximasComBuscaInteligente(anyDouble(), anyDouble(), anyDouble(), any(), any()))
                .thenReturn(List.of(r1, r2, r3));
        when(rotaService.calcularDistanciaKm(anyDouble(), anyDouble(), anyDouble(), anyDouble())).thenReturn(1.0);

        PaginacaoDTO<RotaProximaDTO> resultado = visualizarRotasProximasService.buscarRotasProximas(requestPadrao);

        assertEquals(2, resultado.getConteudo().size());
        assertEquals(3L, resultado.getTotalElementos()); 
        assertEquals(2, resultado.getTotalPaginas());
        assertFalse(resultado.isUltimaPagina());
    }
    @Test
    void buscarRotasProximas_retornaRestritaQuandoPossuiConexao() {
        requestPadrao.setVisibilidade(VisibilidadeRota.RESTRITA);
        OffsetDateTime hora = OffsetDateTime.now(ZoneId.of("America/Sao_Paulo")).plusHours(1);
        Rota rotaRestrita = criarRotaMock("restrita-com-conexao", VisibilidadeRota.RESTRITA, StatusRota.CRIADA, hora);

        when(rotaService.obterUsuariaLogada()).thenReturn(usuariaLogada);
        when(rotaRepository.buscarRotasProximasComBuscaInteligente(anyDouble(), anyDouble(), anyDouble(), any(), any()))
                .thenReturn(List.of(rotaRestrita));
        when(rotaService.calcularDistanciaKm(anyDouble(), anyDouble(), anyDouble(), anyDouble())).thenReturn(1.0);
        
        // Simula que existe conexão ACEITA no banco
        when(conexaoRepository.existeConexaoAtiva(outraUsuaria.getId(), usuariaLogada.getId())).thenReturn(true);

        var resultado = visualizarRotasProximasService.buscarRotasProximas(requestPadrao);
        assertEquals(1, resultado.getConteudo().size());
        assertEquals("restrita-com-conexao", resultado.getConteudo().get(0).id());
    }

    @Test
    void buscarRotasProximas_ignoraRestritaQuandoNaoPossuiConexao() {
        requestPadrao.setVisibilidade(VisibilidadeRota.RESTRITA);
        OffsetDateTime hora = OffsetDateTime.now(ZoneId.of("America/Sao_Paulo")).plusHours(1);
        Rota rotaRestrita = criarRotaMock("restrita-sem-conexao", VisibilidadeRota.RESTRITA, StatusRota.CRIADA, hora);

        when(rotaService.obterUsuariaLogada()).thenReturn(usuariaLogada);
        when(rotaRepository.buscarRotasProximasComBuscaInteligente(anyDouble(), anyDouble(), anyDouble(), any(), any()))
                .thenReturn(List.of(rotaRestrita));
        
        // Simula que NÃO existe conexão
        when(conexaoRepository.existeConexaoAtiva(outraUsuaria.getId(), usuariaLogada.getId())).thenReturn(false);

        RegraNegocioException exception = assertThrows(RegraNegocioException.class, () ->
                visualizarRotasProximasService.buscarRotasProximas(requestPadrao)
        );
        assertEquals("Nenhuma rota encontrada para os filtros selecionados", exception.getMessage());
    }

    @Test
    void buscarRotasProximas_rejetaRaioInvalido_maiorQue50Km() {
        requestPadrao.setRaio(BigDecimal.valueOf(60000.0)); // 60km

        RegraNegocioException exception = assertThrows(RegraNegocioException.class, () ->
                visualizarRotasProximasService.buscarRotasProximas(requestPadrao)
        );
        assertEquals("Raio máximo permitido é 50 km", exception.getMessage());
    }

    @Test
    void buscarRotasProximas_rejetaLatitudeInvalida() {
        requestPadrao.setLatitude(BigDecimal.valueOf(91.0)); // Latitude válida é [-90, 90]

        RegraNegocioException exception = assertThrows(RegraNegocioException.class, () ->
                visualizarRotasProximasService.buscarRotasProximas(requestPadrao)
        );
        assertEquals("Latitude deve estar entre -90 e 90", exception.getMessage());
    }

    @Test
    void buscarRotasProximas_rejetaLongitudeInvalida() {
        requestPadrao.setLongitude(BigDecimal.valueOf(181.0)); // Longitude válida é [-180, 180]

        RegraNegocioException exception = assertThrows(RegraNegocioException.class, () ->
                visualizarRotasProximasService.buscarRotasProximas(requestPadrao)
        );
        assertEquals("Longitude deve estar entre -180 e 180", exception.getMessage());
    }
}