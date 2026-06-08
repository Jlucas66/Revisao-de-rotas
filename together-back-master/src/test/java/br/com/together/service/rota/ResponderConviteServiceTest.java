package br.com.together.service.rota;

import br.com.together.dto.ConviteDetalheDTO;
import br.com.together.exception.RegraNegocioException;
import br.com.together.model.*;
import br.com.together.repository.ConviteRotaRepository;
import br.com.together.repository.ParticipacaoRotaRepository;
import br.com.together.service.NotificacaoService;
import br.com.together.service.RotaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ResponderConviteServiceTest {

    @Mock
    private ConviteRotaRepository conviteRotaRepository;

    @Mock
    private ParticipacaoRotaRepository participacaoRotaRepository;

    @Mock
    private NotificacaoService notificacaoService;

    @Mock
    private RotaService rotaService;

    @InjectMocks
    private ResponderConviteService responderConviteService;

    private Usuaria usuariaLogada;
    private Usuaria usuariaAdmin;
    private Rota rota;
    private ConviteRota convite;
    private PontoEncontro pontoEncontro;
    private Endereco endereco;

    @BeforeEach
    public void setUp() {
        usuariaLogada = new Usuaria();
        usuariaLogada.setId("usuaria-1");
        usuariaLogada.setNome("Ana Silva");

        usuariaAdmin = new Usuaria();
        usuariaAdmin.setId("admin-1");
        usuariaAdmin.setNome("Admin Rota");

        endereco = new Endereco();
        endereco.setLogradouro("Rua das Flores");
        endereco.setBairro("Centro");

        pontoEncontro = new PontoEncontro();
        pontoEncontro.setId("ponto-1");
        pontoEncontro.setNomeLocal("Praça da República");
        pontoEncontro.setLatitude(BigDecimal.valueOf(-8.05));
        pontoEncontro.setLongitude(BigDecimal.valueOf(-34.90));
        pontoEncontro.setEndereco(endereco);
        pontoEncontro.setIgualAoInicioDaRota(false);
        pontoEncontro.setAtualizadoEm(OffsetDateTime.now(ZoneId.of("America/Sao_Paulo")));

        rota = new Rota();
        rota.setId("rota-1");
        rota.setNome("Rota para Recife");
        rota.setNomeOrigem("Jaboatão");
        rota.setNomeDestino("Recife");
        rota.setOrigemLatitude(BigDecimal.valueOf(-8.10));
        rota.setOrigemLongitude(BigDecimal.valueOf(-35.00));
        rota.setHorarioPartida(OffsetDateTime.now(ZoneId.of("America/Sao_Paulo")).plusHours(2));
        rota.setTempoEstimado(35);
        rota.setDistanciaEstimada(12.4);
        rota.setStatus(StatusRota.CRIADA);
        rota.setUsuaria(usuariaAdmin);
        rota.setPontoEncontro(pontoEncontro);
        rota.setLimiteParticipantes(4);
        rota.setCriadoEm(OffsetDateTime.now(ZoneId.of("America/Sao_Paulo")));

        convite = new ConviteRota();
        convite.setId("convite-1");
        convite.setRota(rota);
        convite.setConvidada(usuariaLogada);
        convite.setConvidadaPor(usuariaAdmin);
        convite.setStatus(StatusConvite.PENDENTE);
        convite.setCriadoEm(OffsetDateTime.now(ZoneId.of("America/Sao_Paulo")));
        convite.setExpiraEm(OffsetDateTime.now(ZoneId.of("America/Sao_Paulo")).plusHours(24));

        when(rotaService.obterUsuariaLogada()).thenReturn(usuariaLogada);
        
        // Injetar self para suportar testes de expiração isolada
        ReflectionTestUtils.setField(responderConviteService, "self", responderConviteService);
    }

    // ===== Testes de Sucesso =====

    @Test
    public void testConsultarConviteValido() {
        when(conviteRotaRepository.findByIdAndConvidada("convite-1", usuariaLogada))
                .thenReturn(Optional.of(convite));

        ConviteDetalheDTO dto = responderConviteService.consultarConvite("convite-1");

        assertNotNull(dto);
        assertEquals("convite-1", dto.conviteId());
        assertEquals("rota-1", dto.rotaId());
        assertEquals("PENDENTE", dto.statusConvite());
        assertEquals("Rota para Recife", dto.nomeRota());
        assertNotNull(dto.pontoEncontro());
        assertEquals("Praça da República", dto.pontoEncontro().nomeLocal());
        assertEquals(BigDecimal.valueOf(-8.05), dto.pontoEncontro().latitude());
        assertEquals(BigDecimal.valueOf(-34.90), dto.pontoEncontro().longitude());
        assertFalse(dto.pontoEncontro().igualAoInicioDaRota());

        verify(conviteRotaRepository).findByIdAndConvidada("convite-1", usuariaLogada);
    }

    @Test
    public void testConsultarConviteFallbackPonto() {
        rota.setPontoEncontro(null); // Sem ponto específico
        convite.setRota(rota);

        when(conviteRotaRepository.findByIdAndConvidada("convite-1", usuariaLogada))
                .thenReturn(Optional.of(convite));

        ConviteDetalheDTO dto = responderConviteService.consultarConvite("convite-1");

        assertNotNull(dto);
        assertNotNull(dto.pontoEncontro());
        assertEquals("Jaboatão", dto.pontoEncontro().nomeLocal()); // Fallback para origem
        assertEquals(BigDecimal.valueOf(-8.10), dto.pontoEncontro().latitude());
        assertEquals(BigDecimal.valueOf(-35.00), dto.pontoEncontro().longitude());
        assertTrue(dto.pontoEncontro().igualAoInicioDaRota()); // Marcado como true
    }

    @Test
    public void testAceitarConviteValido() {
        when(conviteRotaRepository.findByIdAndConvidada("convite-1", usuariaLogada))
                .thenReturn(Optional.of(convite));
        when(participacaoRotaRepository.countByRotaAndStatus(rota, StatusParticipacao.NO_ROTA))
                .thenReturn(2); // 2 participantes, limite é 4
        when(participacaoRotaRepository.findByRotaAndUsuaria(rota, usuariaLogada))
                .thenReturn(Optional.empty()); // Não existe participação anterior

        Map<String, Object> resposta = responderConviteService.aceitarConvite("convite-1");

        assertEquals("Você entrou na rota", resposta.get("mensagem"));
        assertEquals("ACEITO", resposta.get("statusConvite"));
        assertEquals("NO_ROTA", resposta.get("statusParticipacao"));
        assertTrue((Boolean) resposta.get("confirmacaoPontoEncontro"));

        verify(conviteRotaRepository, times(1)).save(any(ConviteRota.class)); // Save do convite ao aceitar
        verify(participacaoRotaRepository, times(1)).save(any(ParticipacaoRota.class)); // Save da participação
        verify(notificacaoService, times(1)).enviarNotificacao(eq("admin-1"), eq("Convite Aceito"), anyString());
    }

    @Test
    public void testRecusarConviteValido() {
        when(conviteRotaRepository.findByIdAndConvidada("convite-1", usuariaLogada))
                .thenReturn(Optional.of(convite));

        Map<String, Object> resposta = responderConviteService.recusarConvite("convite-1");

        assertEquals("Convite recusado", resposta.get("mensagem"));
        assertEquals("RECUSADO", resposta.get("statusConvite"));

        verify(conviteRotaRepository, times(1)).save(any(ConviteRota.class));
        verify(notificacaoService, times(1)).enviarNotificacao(eq("admin-1"), eq("Convite Recusado"), anyString());
    }

    // ===== Testes de Falha =====

    @Test
    public void testAceitarConviteExpirado() {
        convite.setExpiraEm(OffsetDateTime.now(ZoneId.of("America/Sao_Paulo")).minusHours(1)); // Expirado

        when(conviteRotaRepository.findByIdAndConvidada("convite-1", usuariaLogada))
                .thenReturn(Optional.of(convite));

        RegraNegocioException exception = assertThrows(RegraNegocioException.class, () -> {
            responderConviteService.aceitarConvite("convite-1");
        });

        assertEquals("Este convite expirou", exception.getMessage());
    }

    @Test
    public void testAceitarConviteRotaIndisponivel() {
        rota.setStatus(StatusRota.CANCELADA); // Rota cancelada

        when(conviteRotaRepository.findByIdAndConvidada("convite-1", usuariaLogada))
                .thenReturn(Optional.of(convite));

        RegraNegocioException exception = assertThrows(RegraNegocioException.class, () -> {
            responderConviteService.aceitarConvite("convite-1");
        });

        assertEquals("Esta rota não está mais disponível", exception.getMessage());
    }

    @Test
    public void testAceitarConviteRotaCheia() {
        when(conviteRotaRepository.findByIdAndConvidada("convite-1", usuariaLogada))
                .thenReturn(Optional.of(convite));
        when(participacaoRotaRepository.countByRotaAndStatus(rota, StatusParticipacao.NO_ROTA))
                .thenReturn(4); // 4 participantes, limite é 4 (CHEIA)

        RegraNegocioException exception = assertThrows(RegraNegocioException.class, () -> {
            responderConviteService.aceitarConvite("convite-1");
        });

        assertEquals("Esta rota está cheia", exception.getMessage());
    }

    @Test
    public void testAceitarConviteDeOutraUsuaria() {
        Usuaria outraUsuaria = new Usuaria();
        outraUsuaria.setId("outra-usuaria-1");

        when(conviteRotaRepository.findByIdAndConvidada("convite-1", usuariaLogada))
                .thenReturn(Optional.empty()); // Convite não pertence à usuária logada

        RegraNegocioException exception = assertThrows(RegraNegocioException.class, () -> {
            responderConviteService.aceitarConvite("convite-1");
        });

        assertEquals("Convite não encontrado ou não pertence a você", exception.getMessage());
    }

    @Test
    public void testAceitarConviteJaAceito() {
        convite.setStatus(StatusConvite.ACEITO); // Já aceito

        when(conviteRotaRepository.findByIdAndConvidada("convite-1", usuariaLogada))
                .thenReturn(Optional.of(convite));

        RegraNegocioException exception = assertThrows(RegraNegocioException.class, () -> {
            responderConviteService.aceitarConvite("convite-1");
        });

        assertEquals("Este convite já foi respondido", exception.getMessage());
    }

    @Test
    public void testAceitarConviteJaRecusado() {
        convite.setStatus(StatusConvite.RECUSADO); // Já recusado

        when(conviteRotaRepository.findByIdAndConvidada("convite-1", usuariaLogada))
                .thenReturn(Optional.of(convite));

        RegraNegocioException exception = assertThrows(RegraNegocioException.class, () -> {
            responderConviteService.aceitarConvite("convite-1");
        });

        assertEquals("Este convite já foi respondido", exception.getMessage());
    }

    // ===== Testes de Validações Específicas =====

    @Test
    public void testConfirmacaoPontoEncontro() {
        ParticipacaoRota participacao = new ParticipacaoRota();
        participacao.setRota(rota);
        participacao.setUsuaria(usuariaLogada);

        when(conviteRotaRepository.findByIdAndConvidada("convite-1", usuariaLogada))
                .thenReturn(Optional.of(convite));
        when(participacaoRotaRepository.countByRotaAndStatus(rota, StatusParticipacao.NO_ROTA))
                .thenReturn(1);
        when(participacaoRotaRepository.findByRotaAndUsuaria(rota, usuariaLogada))
                .thenReturn(Optional.of(participacao));

        Map<String, Object> resposta = responderConviteService.aceitarConvite("convite-1");

        // Capturar o objeto ParticipacaoRota salvo
        verify(participacaoRotaRepository).save(argThat(p ->
                p.getConfirmouPontoEncontro() &&
                p.getConfirmouPontoEncontroEm() != null
        ));

        assertTrue((Boolean) resposta.get("confirmacaoPontoEncontro"));
    }

    @Test
    public void testAceitarNaoEscalonaPrivilegios() {
        ParticipacaoRota participacao = new ParticipacaoRota();

        when(conviteRotaRepository.findByIdAndConvidada("convite-1", usuariaLogada))
                .thenReturn(Optional.of(convite));
        when(participacaoRotaRepository.countByRotaAndStatus(rota, StatusParticipacao.NO_ROTA))
                .thenReturn(1);
        when(participacaoRotaRepository.findByRotaAndUsuaria(rota, usuariaLogada))
                .thenReturn(Optional.of(participacao));

        responderConviteService.aceitarConvite("convite-1");

        // Verificar que ehAdmin foi definido como false (sem escalonamento)
        verify(participacaoRotaRepository).save(argThat(p -> !p.getEhAdmin()));
    }
}
