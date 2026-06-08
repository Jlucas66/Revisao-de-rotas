package br.com.together.service.rota;

import br.com.together.dto.response.ParticipantesRotaResponse;
import br.com.together.exception.RegraNegocioException;
import br.com.together.model.*;
import br.com.together.repository.ConfiguracaoVisibilidadeRepository;
import br.com.together.repository.ParticipacaoRotaRepository;
import br.com.together.repository.RotaRepository;
import br.com.together.service.RotaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes do GerenciarParticipantesRotaService - Visualizar Participantes")
class GerenciarParticipantesRotaServiceTest {

    @Mock
    private RotaRepository rotaRepository;

    @Mock
    private ParticipacaoRotaRepository participacaoRotaRepository;

    @Mock
    private ConfiguracaoVisibilidadeRepository configuracaoVisibilidadeRepository;

    @Mock
    private RotaService rotaService;

    @InjectMocks
    private GerenciarParticipantesRotaService gerenciarParticipantesRotaService;

    private Usuaria usuariaLogada;
    private Usuaria usuariaAdmin;
    private Usuaria usuaria3;
    private Rota rota;
    private ParticipacaoRota participacaoLogada;
    private ParticipacaoRota participacaoAdmin;
    private ParticipacaoRota participacao3;

    @BeforeEach
    void setUp() {
        // Criar usuárias
        usuariaLogada = criarUsuaria("user-logada", "Usuária Logada", "logada@test.com");
        usuariaAdmin = criarUsuaria("user-admin", "Admin Rota", "admin@test.com");
        usuaria3 = criarUsuaria("user-3", "Terceira Participante", "terceira@test.com");

        // Configurar SecurityContextHolder com usuária logada
        Authentication auth = new UsernamePasswordAuthenticationToken(usuariaLogada, null);
        SecurityContextHolder.getContext().setAuthentication(auth);

        // Criar rota
        rota = new Rota();
        rota.setId("rota-123");
        rota.setNome("Rota de Teste");
        rota.setOrigemLatitude(BigDecimal.valueOf(-23.5505));
        rota.setOrigemLongitude(BigDecimal.valueOf(-46.6333));
        rota.setDestinoLatitude(BigDecimal.valueOf(-23.5505));
        rota.setDestinoLongitude(BigDecimal.valueOf(-46.6333));
        rota.setHorarioPartida(OffsetDateTime.now(ZoneId.of("America/Sao_Paulo")));
        rota.setVisibilidade(VisibilidadeRota.ABERTA);
        rota.setStatus(StatusRota.EM_ANDAMENTO);

        // Criar participações
        participacaoLogada = criarParticipacao(rota, usuariaLogada, false);
        participacaoAdmin = criarParticipacao(rota, usuariaAdmin, true);
        participacao3 = criarParticipacao(rota, usuaria3, false);

        // Mockar rotaService para retornar usuária logada
        when(rotaService.obterUsuariaLogada()).thenReturn(usuariaLogada);
    }

    @Test
    @DisplayName("Deve listar participantes com sucesso")
    void testListarParticipantesComSucesso() {
        // Given
        when(rotaRepository.findById("rota-123")).thenReturn(Optional.of(rota));
        when(participacaoRotaRepository.findByRotaAndUsuaria(rota, usuariaLogada))
                .thenReturn(Optional.of(participacaoLogada));
        when(participacaoRotaRepository.findByRotaAndStatus(rota, StatusParticipacao.NO_ROTA))
                .thenReturn(List.of(participacaoLogada, participacaoAdmin, participacao3));
        when(configuracaoVisibilidadeRepository.findByUsuaria(any())).thenReturn(Optional.empty());

        // When
        ParticipantesRotaResponse response = gerenciarParticipantesRotaService.listarParticipantes("rota-123");

        // Then
        assertNotNull(response);
        assertEquals(3, response.items().size());
        assertNull(response.mensagem());
        assertEquals(1, response.items().stream().filter(p -> p.ehAdmin()).count());
    }

    @Test
    @DisplayName("Deve retornar mensagem quando há apenas uma participante")
    void testUnicaParticipante() {
        // Given
        when(rotaRepository.findById("rota-123")).thenReturn(Optional.of(rota));
        when(participacaoRotaRepository.findByRotaAndUsuaria(rota, usuariaLogada))
                .thenReturn(Optional.of(participacaoLogada));
        when(participacaoRotaRepository.findByRotaAndStatus(rota, StatusParticipacao.NO_ROTA))
                .thenReturn(List.of(participacaoLogada));

        // When
        ParticipantesRotaResponse response = gerenciarParticipantesRotaService.listarParticipantes("rota-123");

        // Then
        assertNotNull(response);
        assertEquals(0, response.items().size());
        assertEquals("Você é a única participante desta rota", response.mensagem());
    }

    @Test
    @DisplayName("Deve lançar exceção quando rota não existe")
    void testRotaNaoExiste() {
        // Given
        when(rotaRepository.findById("rota-inexistente")).thenReturn(Optional.empty());

        // When & Then
        assertThrows(RegraNegocioException.class, 
                () -> gerenciarParticipantesRotaService.listarParticipantes("rota-inexistente"));
    }

    @Test
    @DisplayName("Deve lançar exceção quando usuária não é participante")
    void testUsuariaNaoParticipante() {
        // Given
        when(rotaRepository.findById("rota-123")).thenReturn(Optional.of(rota));
        when(participacaoRotaRepository.findByRotaAndUsuaria(rota, usuariaLogada))
                .thenReturn(Optional.empty());

        // When & Then
        assertThrows(RegraNegocioException.class,
                () -> gerenciarParticipantesRotaService.listarParticipantes("rota-123"));
    }

    @Test
    @DisplayName("Deve lançar exceção quando participação não está ativa")
    void testParticipacaoInativa() {
        // Given
        participacaoLogada.setStatus(StatusParticipacao.SAIU);
        when(rotaRepository.findById("rota-123")).thenReturn(Optional.of(rota));
        when(participacaoRotaRepository.findByRotaAndUsuaria(rota, usuariaLogada))
                .thenReturn(Optional.of(participacaoLogada));

        // When & Then
        assertThrows(RegraNegocioException.class,
                () -> gerenciarParticipantesRotaService.listarParticipantes("rota-123"));
    }

    @Test
    @DisplayName("Deve ocultar foto quando visibilidade é NINGUEM")
    void testOcultarFotoComVisibilidadeNinguem() {
        // Given
        ConfiguracaoVisibilidade config = new ConfiguracaoVisibilidade();
        config.setFoto(TipoVisibilidadeEnum.NINGUEM);
        usuaria3.setFotoPerfil("https://foto.example.com");

        when(rotaRepository.findById("rota-123")).thenReturn(Optional.of(rota));
        when(participacaoRotaRepository.findByRotaAndUsuaria(rota, usuariaLogada))
                .thenReturn(Optional.of(participacaoLogada));
        when(participacaoRotaRepository.findByRotaAndStatus(rota, StatusParticipacao.NO_ROTA))
                .thenReturn(List.of(participacao3));
        when(configuracaoVisibilidadeRepository.findByUsuaria(usuaria3))
                .thenReturn(Optional.of(config));

        // When
        ParticipantesRotaResponse response = gerenciarParticipantesRotaService.listarParticipantes("rota-123");

        // Then
        assertNotNull(response);
        assertEquals(1, response.items().size());
        assertNull(response.items().get(0).fotoPerfil());
    }

    @Test
    @DisplayName("Deve mostrar administradora com ehAdmin=true")
    void testIdentificarAdministradora() {
        // Given
        when(rotaRepository.findById("rota-123")).thenReturn(Optional.of(rota));
        when(participacaoRotaRepository.findByRotaAndUsuaria(rota, usuariaLogada))
                .thenReturn(Optional.of(participacaoLogada));
        when(participacaoRotaRepository.findByRotaAndStatus(rota, StatusParticipacao.NO_ROTA))
                .thenReturn(List.of(participacaoLogada, participacaoAdmin));
        when(configuracaoVisibilidadeRepository.findByUsuaria(any())).thenReturn(Optional.empty());

        // When
        ParticipantesRotaResponse response = gerenciarParticipantesRotaService.listarParticipantes("rota-123");

        // Then
        assertNotNull(response);
        var admin = response.items().stream().filter(p -> p.ehAdmin()).findFirst();
        assertTrue(admin.isPresent());
        assertEquals("Admin Rota", admin.get().nome());
    }

    @Test
    @DisplayName("Deve lançar exceção com mensagem descritiva em erro desconhecido")
    void testErroDesconhecido() throws Exception {
        // Given
        when(rotaRepository.findById("rota-123")).thenThrow(new RuntimeException("Erro de conexão"));

        // When & Then
        assertThrows(RegraNegocioException.class,
                () -> gerenciarParticipantesRotaService.listarParticipantes("rota-123"));
    }

    //// ===== METÓDOS AUXILIARES =====

    private Usuaria criarUsuaria(String id, String nome, String email) {
        Usuaria usuaria = new Usuaria(
                nome,
                "12345678901",
                email,
                "senhaHashada123",
                "11987654321",
                "Bio de teste",
                "https://foto.example.com",
                true,
                LocalDate.of(1995, 5, 15)
        );
        usuaria.setId(id);
        usuaria.setStatusConta(StatusConta.ATIVA);
        usuaria.setDataCadastro(LocalDateTime.now(ZoneId.of("America/Sao_Paulo")));
        usuaria.setModificacaoConta(LocalDateTime.now(ZoneId.of("America/Sao_Paulo")));
        return usuaria;
    }

    private ParticipacaoRota criarParticipacao(Rota rota, Usuaria usuaria, Boolean ehAdmin) {
        ParticipacaoRota participacao = new ParticipacaoRota();
        participacao.setId("participacao-" + usuaria.getId());
        participacao.setRota(rota);
        participacao.setUsuaria(usuaria);
        participacao.setEhAdmin(ehAdmin);
        participacao.setStatus(StatusParticipacao.NO_ROTA);
        participacao.setDataEntrada(OffsetDateTime.now(ZoneId.of("America/Sao_Paulo")));
        return participacao;
    }
}
