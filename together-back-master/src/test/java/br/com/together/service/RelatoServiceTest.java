package br.com.together.service;

import br.com.together.dto.RelatoDetalheDTO;
import br.com.together.dto.ReacaoRelatoRespostaDTO;
import br.com.together.exception.RegraNegocioException;
import br.com.together.model.*;
import br.com.together.repository.InteracaoRelatoRepository;
import br.com.together.repository.RelatoRepository;
import br.com.together.request.InteracaoRelatoRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes do RelatoService - Reagir a Relato (Feedback)")
class RelatoServiceTest {

    @Mock
    private RelatoRepository relatoRepository;

    @Mock
    private InteracaoRelatoRepository interacaoRelatoRepository;

    @InjectMocks
    private RelatoService relatoService;

    private Usuaria usuariaAutenticada;
    private Usuaria autorRelato;
    private Relato relatoExistente;
    private InteracaoRelatoRequest requestConfirmacao;
    private InteracaoRelatoRequest requestDenuncia;

    @BeforeEach
    void setUp() {
        usuariaAutenticada = new Usuaria(
                "Maria Silva",
                "12345678901",
                "maria@example.com",
                "senhaHashada123",
                "11987654321",
                "Sou uma mulher incrível",
                "https://foto.example.com",
                true,
                LocalDate.of(1995, 5, 15)
        );
        usuariaAutenticada.setId("user-maria");
        usuariaAutenticada.setStatusConta(StatusConta.ATIVA);
        usuariaAutenticada.setDataCadastro(LocalDateTime.now(ZoneId.of("America/Sao_Paulo")));
        usuariaAutenticada.setModificacaoConta(LocalDateTime.now(ZoneId.of("America/Sao_Paulo")));

        autorRelato = new Usuaria(
                "Ana Costa",
                "98765432101",
                "ana@example.com",
                "senhaHashada456",
                "11912345678",
                "Moradora da zona leste",
                "https://foto.example.com",
                true,
                LocalDate.of(1990, 8, 20)
        );
        autorRelato.setId("user-ana");
        autorRelato.setStatusConta(StatusConta.ATIVA);
        autorRelato.setDataCadastro(LocalDateTime.now(ZoneId.of("America/Sao_Paulo")));
        autorRelato.setModificacaoConta(LocalDateTime.now(ZoneId.of("America/Sao_Paulo")));

        relatoExistente = new Relato();
        relatoExistente.setId("relato-123");
        relatoExistente.setDescricao("Assalto na rua X");
        relatoExistente.setTipo(TipoRelatoEnum.ASSALTO);
        relatoExistente.setNivelRisco(NivelRiscoEnum.ALTO);
        relatoExistente.setLatitude(BigDecimal.valueOf(-23.5505));
        relatoExistente.setLongitude(BigDecimal.valueOf(-46.6333));
        relatoExistente.setHorarioOcorrido(OffsetDateTime.now(ZoneId.of("America/Sao_Paulo")));
        relatoExistente.setHorarioEnvio(OffsetDateTime.now(ZoneId.of("America/Sao_Paulo")));
        relatoExistente.setUsuaria(autorRelato);

        requestConfirmacao = new InteracaoRelatoRequest(TipoInteracaoEnum.CONFIRMACAO, null);
        requestDenuncia = new InteracaoRelatoRequest(TipoInteracaoEnum.DENUNCIA, null);
    }

    // ===================================================================
    // TESTES: registrarInteracao() - Registrar Feedback
    // ===================================================================

    @Test
    @DisplayName("✅ Deve registrar interação CONFIRMACAO com sucesso para novo usuário")
    void testeRegistrarInteracaoConfirmacaoNova() {
        // ARRANGE
        when(relatoRepository.findById("relato-123")).thenReturn(Optional.of(relatoExistente));
        when(interacaoRelatoRepository.findByRelatoIdAndUsuariaId("relato-123", "user-maria"))
                .thenReturn(Optional.empty());
        when(interacaoRelatoRepository.countByRelatoIdAndTipoInteracao("relato-123", TipoInteracaoEnum.CONFIRMACAO))
                .thenReturn(1L);
        when(interacaoRelatoRepository.countByRelatoIdAndTipoInteracao("relato-123", TipoInteracaoEnum.DENUNCIA))
                .thenReturn(0L);

        // ACT
        ReacaoRelatoRespostaDTO response = relatoService.registrarInteracao("relato-123", requestConfirmacao, usuariaAutenticada);

        // ASSERT
        ArgumentCaptor<InteracaoRelato> captor = ArgumentCaptor.forClass(InteracaoRelato.class);
        verify(interacaoRelatoRepository, times(1)).save(captor.capture());
        
        InteracaoRelato salva = captor.getValue();
        assertEquals(TipoInteracaoEnum.CONFIRMACAO, salva.getTipoInteracao());
        assertEquals(relatoExistente, salva.getRelato());
        assertEquals(usuariaAutenticada, salva.getUsuaria());
        
        // Verifica resposta
        assertEquals("relato-123", response.reportId());
        assertEquals(1L, response.quantidadeConfirmacoes());
        assertEquals(0L, response.quantidadeDenuncias());
        assertNotNull(response.nivelConfianca());
    }

    @Test
    @DisplayName("✅ Deve registrar interação DENUNCIA com sucesso para novo usuário")
    void testeRegistrarInteracaoDenunciaNova() {
        // ARRANGE
        when(relatoRepository.findById("relato-123")).thenReturn(Optional.of(relatoExistente));
        when(interacaoRelatoRepository.findByRelatoIdAndUsuariaId("relato-123", "user-maria"))
                .thenReturn(Optional.empty());
        when(interacaoRelatoRepository.countByRelatoIdAndTipoInteracao("relato-123", TipoInteracaoEnum.CONFIRMACAO))
                .thenReturn(0L);
        when(interacaoRelatoRepository.countByRelatoIdAndTipoInteracao("relato-123", TipoInteracaoEnum.DENUNCIA))
                .thenReturn(1L);

        // ACT
        ReacaoRelatoRespostaDTO response = relatoService.registrarInteracao("relato-123", requestDenuncia, usuariaAutenticada);

        // ASSERT
        ArgumentCaptor<InteracaoRelato> captor = ArgumentCaptor.forClass(InteracaoRelato.class);
        verify(interacaoRelatoRepository, times(1)).save(captor.capture());
        
        InteracaoRelato salva = captor.getValue();
        assertEquals(TipoInteracaoEnum.DENUNCIA, salva.getTipoInteracao());
        
        // Verifica resposta
        assertEquals("relato-123", response.reportId());
        assertEquals(0L, response.quantidadeConfirmacoes());
        assertEquals(1L, response.quantidadeDenuncias());
        assertNotNull(response.nivelConfianca());
    }

    @Test
    @DisplayName("✅ Deve ser idempotente: ignorar segundo voto idêntico")
    void testeRegistrarInteracaoIdempotente() {
        // ARRANGE - Usuária já votou em CONFIRMACAO
        InteracaoRelato interacaoExistente = new InteracaoRelato();
        interacaoExistente.setId("interacao-1");
        interacaoExistente.setRelato(relatoExistente);
        interacaoExistente.setUsuaria(usuariaAutenticada);
        interacaoExistente.setTipoInteracao(TipoInteracaoEnum.CONFIRMACAO);
        interacaoExistente.setDataInteracao(OffsetDateTime.now(ZoneId.of("America/Sao_Paulo")));

        when(relatoRepository.findById("relato-123")).thenReturn(Optional.of(relatoExistente));
        when(interacaoRelatoRepository.findByRelatoIdAndUsuariaId("relato-123", "user-maria"))
                .thenReturn(Optional.of(interacaoExistente));
        when(interacaoRelatoRepository.countByRelatoIdAndTipoInteracao("relato-123", TipoInteracaoEnum.CONFIRMACAO))
                .thenReturn(5L);
        when(interacaoRelatoRepository.countByRelatoIdAndTipoInteracao("relato-123", TipoInteracaoEnum.DENUNCIA))
                .thenReturn(1L);

        // ACT - Tenta votar em CONFIRMACAO novamente
        ReacaoRelatoRespostaDTO response = relatoService.registrarInteracao("relato-123", requestConfirmacao, usuariaAutenticada);

        // ASSERT - Deve apenas retornar sem atualizar ou salvar
        verify(interacaoRelatoRepository, never()).save(any());
        
        // Verifica que retorna contadores atuais
        assertEquals("relato-123", response.reportId());
        assertEquals(5L, response.quantidadeConfirmacoes());
        assertEquals(1L, response.quantidadeDenuncias());
    }

    @Test
    @DisplayName("✅ Deve atualizar voto quando muda de CONFIRMACAO para DENUNCIA")
    void testeRegistrarInteracaoMudancaVoto() {
        // ARRANGE - Usuária já votou em CONFIRMACAO
        InteracaoRelato interacaoExistente = new InteracaoRelato();
        interacaoExistente.setId("interacao-1");
        interacaoExistente.setRelato(relatoExistente);
        interacaoExistente.setUsuaria(usuariaAutenticada);
        interacaoExistente.setTipoInteracao(TipoInteracaoEnum.CONFIRMACAO);
        interacaoExistente.setDataInteracao(OffsetDateTime.now(ZoneId.of("America/Sao_Paulo")));

        when(relatoRepository.findById("relato-123")).thenReturn(Optional.of(relatoExistente));
        when(interacaoRelatoRepository.findByRelatoIdAndUsuariaId("relato-123", "user-maria"))
                .thenReturn(Optional.of(interacaoExistente));
        when(interacaoRelatoRepository.countByRelatoIdAndTipoInteracao("relato-123", TipoInteracaoEnum.CONFIRMACAO))
                .thenReturn(4L);
        when(interacaoRelatoRepository.countByRelatoIdAndTipoInteracao("relato-123", TipoInteracaoEnum.DENUNCIA))
                .thenReturn(2L);

        // ACT - Muda para DENUNCIA
        ReacaoRelatoRespostaDTO response = relatoService.registrarInteracao("relato-123", requestDenuncia, usuariaAutenticada);

        // ASSERT
        ArgumentCaptor<InteracaoRelato> captor = ArgumentCaptor.forClass(InteracaoRelato.class);
        verify(interacaoRelatoRepository, times(1)).save(captor.capture());
        
        InteracaoRelato atualizada = captor.getValue();
        assertEquals(TipoInteracaoEnum.DENUNCIA, atualizada.getTipoInteracao());
        assertEquals("interacao-1", atualizada.getId());
        
        // Verifica resposta
        assertEquals("relato-123", response.reportId());
        assertEquals(4L, response.quantidadeConfirmacoes());
        assertEquals(2L, response.quantidadeDenuncias());
        assertNotNull(response.nivelConfianca());
    }

    @Test
    @DisplayName("❌ Deve lançar erro ao tentar votar no próprio relato")
    void testeRegistrarInteracaoVotoPropio() {
        // ARRANGE - usuária é o autor do relato
        Relato relatoDaUsuaria = new Relato();
        relatoDaUsuaria.setId("relato-proprio");
        relatoDaUsuaria.setUsuaria(usuariaAutenticada); // mesma usuária
        relatoDaUsuaria.setDescricao("Meu relato");

        when(relatoRepository.findById("relato-proprio")).thenReturn(Optional.of(relatoDaUsuaria));

        // ACT & ASSERT
        assertThrows(RegraNegocioException.class, () -> {
            relatoService.registrarInteracao("relato-proprio", requestConfirmacao, usuariaAutenticada);
        }, "Você não pode avaliar o seu próprio relato.");

        verify(interacaoRelatoRepository, never()).save(any());
    }

    @Test
    @DisplayName("❌ Deve lançar erro se relato não existe")
    void testeRegistrarInteracaoRelatoInexistente() {
        // ARRANGE
        when(relatoRepository.findById("relato-inexistente")).thenReturn(Optional.empty());

        // ACT & ASSERT
        assertThrows(RegraNegocioException.class, () -> {
            relatoService.registrarInteracao("relato-inexistente", requestConfirmacao, usuariaAutenticada);
        }, "Relato não encontrado.");

        verify(interacaoRelatoRepository, never()).save(any());
    }

    // ===================================================================
    // TESTES: buscarDetalhe() - Obter Estatísticas de Feedback
    // ===================================================================

    @Test
    @DisplayName("✅ Deve retornar contadores de confirmações e denúncias")
    void testeBuscarDetalheSucesso() {
        // ARRANGE
        when(relatoRepository.findById("relato-123")).thenReturn(Optional.of(relatoExistente));
        when(interacaoRelatoRepository.countByRelatoIdAndTipoInteracao("relato-123", TipoInteracaoEnum.CONFIRMACAO))
                .thenReturn(5L);
        when(interacaoRelatoRepository.countByRelatoIdAndTipoInteracao("relato-123", TipoInteracaoEnum.DENUNCIA))
                .thenReturn(2L);

        // ACT
        RelatoDetalheDTO detalhe = relatoService.buscarDetalhe("relato-123");

        // ASSERT
        assertNotNull(detalhe);
        assertEquals("relato-123", detalhe.id());
        assertEquals(5L, detalhe.confirmacoes());
        assertEquals(2L, detalhe.denuncias());
        assertNotNull(detalhe.nivelConfianca());
        // Fórmula: (5-2)/(5+2)*100 = 42.86% → MEDIO (30% <= x < 70%)
        assertEquals(NivelConfiancaEnum.MEDIO, detalhe.nivelConfianca());
        
        verify(relatoRepository, times(1)).findById("relato-123");
        verify(interacaoRelatoRepository, times(2)).countByRelatoIdAndTipoInteracao(anyString(), any());
    }

    @Test
    @DisplayName("✅ Deve retornar zero para confirmações e denúncias se relato sem feedback")
    void testeBuscarDetalheZeroFeedback() {
        // ARRANGE
        when(relatoRepository.findById("relato-123")).thenReturn(Optional.of(relatoExistente));
        when(interacaoRelatoRepository.countByRelatoIdAndTipoInteracao("relato-123", TipoInteracaoEnum.CONFIRMACAO))
                .thenReturn(0L);
        when(interacaoRelatoRepository.countByRelatoIdAndTipoInteracao("relato-123", TipoInteracaoEnum.DENUNCIA))
                .thenReturn(0L);

        // ACT
        RelatoDetalheDTO detalhe = relatoService.buscarDetalhe("relato-123");

        // ASSERT
        assertNotNull(detalhe);
        assertEquals(0L, detalhe.confirmacoes());
        assertEquals(0L, detalhe.denuncias());
        assertNotNull(detalhe.nivelConfianca());
        assertEquals(NivelConfiancaEnum.MEDIO, detalhe.nivelConfianca());
    }

    @Test
    @DisplayName("❌ Deve lançar erro se relato não existe")
    void testeBuscarDetalheRelatoInexistente() {
        // ARRANGE
        when(relatoRepository.findById("relato-inexistente")).thenReturn(Optional.empty());

        // ACT & ASSERT
        assertThrows(RegraNegocioException.class, () -> {
            relatoService.buscarDetalhe("relato-inexistente");
        }, "Relato não encontrado.");
    }
}
