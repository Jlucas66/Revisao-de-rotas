package br.com.together.service;

import br.com.together.dto.PaginacaoDTO;
import br.com.together.dto.UsuariaDTO;
import br.com.together.exception.RegraNegocioException;
import br.com.together.model.*;
import br.com.together.repository.*;
import br.com.together.request.ExcluirContaRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes do UsuariaService - UC06 Excluir Conta")
class UsuariaServiceTest {

    @Mock
    private UsuariaRepository usuariaRepository;

    @Mock
    private RelatoRepository relatoRepository;

    @Mock
    private TokenConfirmacaoRepository tokenConfirmacaoRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private LogoutService logoutService;

    @InjectMocks
    private UsuariaService usuariaService;

    private Usuaria usuariaAutenticada;
    private ExcluirContaRequest requestValida;
    private String tokenJWT;

    @BeforeEach
    void setUp() {
        // Criar usuária teste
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
        usuariaAutenticada.setId(UUID.randomUUID().toString());
        usuariaAutenticada.setStatusConta(StatusConta.ATIVA);
        usuariaAutenticada.setDataCadastro(LocalDateTime.now(ZoneId.of("America/Sao_Paulo")));
        usuariaAutenticada.setModificacaoConta(LocalDateTime.now(ZoneId.of("America/Sao_Paulo")));

        // Request válida
        requestValida = new ExcluirContaRequest("senha123", "Vou sair do app");
        tokenJWT = "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...";
    }

    // ===================================================================
    // TESTES: Excluir Conta com Sucesso
    // ===================================================================

    @Test
    @DisplayName("✅ Deve excluir conta com sucesso quando autenticação e senha são válidas")
    void testeExcluirContaSucesso() {
        // ARRANGE - Preparar
        autenticarUsuaria();
        when(passwordEncoder.matches("senha123", usuariaAutenticada.getPassword()))
                .thenReturn(true);
        when(relatoRepository.findByUsuaria(usuariaAutenticada, Pageable.unpaged()))
                .thenReturn(new PageImpl<>(new ArrayList<>()));

        // ACT - Executar
        assertDoesNotThrow(() -> usuariaService.excluirConta(requestValida, tokenJWT));

        // ASSERT - Verificar
        assertEquals(StatusConta.EXCLUIDA, usuariaAutenticada.getStatusConta());
        assertNull(usuariaAutenticada.getCpf());
        assertNull(usuariaAutenticada.getDataNascimento());
        assertEquals("Usuária Excluída", usuariaAutenticada.getNome());
        assertTrue(usuariaAutenticada.getEmail().endsWith("-excluida@together.com.br"));
        
        // Verificar chamadas aos repositórios
        verify(tokenConfirmacaoRepository).deleteByUsuaria(usuariaAutenticada);
        verify(usuariaRepository).save(usuariaAutenticada);
        verify(logoutService).realizarLogout(tokenJWT);
    }

    @Test
    @DisplayName("✅ Deve anonimizar todos os dados pessoais obrigatoriamente (LGPD)")
    void testeAnonimizacaoDadosPessoaisCompleta() {
        // ARRANGE
        autenticarUsuaria();
        when(passwordEncoder.matches("senha123", usuariaAutenticada.getPassword()))
                .thenReturn(true);
        when(relatoRepository.findByUsuaria(usuariaAutenticada, Pageable.unpaged()))
                .thenReturn(new PageImpl<>(new ArrayList<>()));

        String cpfOriginal = usuariaAutenticada.getCpf();
        String emailOriginal = usuariaAutenticada.getEmail();
        LocalDate dataNascimentoOriginal = usuariaAutenticada.getDataNascimento();
        String telefonOriginal = usuariaAutenticada.getTelefone();

        // ACT
        usuariaService.excluirConta(requestValida, tokenJWT);

        // ASSERT - Verificar que TODOS os dados sensíveis foram anonimizados
        assertNull(usuariaAutenticada.getCpf(), "CPF deve ser null");
        assertNull(usuariaAutenticada.getDataNascimento(), "DataNascimento deve ser null");
        assertNull(usuariaAutenticada.getTelefone(), "Telefone deve ser null");
        assertNull(usuariaAutenticada.getBio(), "Bio deve ser null");
        assertNull(usuariaAutenticada.getFotoPerfil(), "FotoPerfil deve ser null");
        
        assertNotEquals(cpfOriginal, usuariaAutenticada.getCpf());
        assertNotEquals(emailOriginal, usuariaAutenticada.getEmail());
        assertNotEquals(dataNascimentoOriginal, usuariaAutenticada.getDataNascimento());
        assertNotEquals(telefonOriginal, usuariaAutenticada.getTelefone());
    }

    @Test
    @DisplayName("✅ Deve anonimizar relatos da usuária mantendo integridade referencial")
    void testeAnonimizacaoRelatos() {
        // ARRANGE
        autenticarUsuaria();
        
        Relato relato1 = new Relato();
        relato1.setId(UUID.randomUUID().toString());
        relato1.setDescricao("Relato importante 1");
        relato1.setUsuaria(usuariaAutenticada);
        
        Relato relato2 = new Relato();
        relato2.setId(UUID.randomUUID().toString());
        relato2.setDescricao("Relato importante 2");
        relato2.setUsuaria(usuariaAutenticada);
        
        List<Relato> relatos = List.of(relato1, relato2);
        
        when(passwordEncoder.matches("senha123", usuariaAutenticada.getPassword()))
                .thenReturn(true);
        when(relatoRepository.findByUsuaria(usuariaAutenticada, Pageable.unpaged()))
                .thenReturn(new PageImpl<>(relatos));

        // ACT
        usuariaService.excluirConta(requestValida, tokenJWT);

        // ASSERT - Verificar que descrições foram anonimizadas
        verify(relatoRepository, times(2)).save(any(Relato.class));
        assertTrue(relato1.getDescricao() == null || relato1.getDescricao().isEmpty(),
                "Descrição do relato 1 deve ser nula ou vazia");
        assertTrue(relato2.getDescricao() == null || relato2.getDescricao().isEmpty(),
                "Descrição do relato 2 deve ser nula ou vazia");
    }

    @Test
    @DisplayName("✅ Deve deletar tokens de confirmação da usuária")
    void testeDelecaoTokensConfirmacao() {
        // ARRANGE
        autenticarUsuaria();
        when(passwordEncoder.matches("senha123", usuariaAutenticada.getPassword()))
                .thenReturn(true);
        when(relatoRepository.findByUsuaria(usuariaAutenticada, Pageable.unpaged()))
                .thenReturn(new PageImpl<>(new ArrayList<>()));

        // ACT
        usuariaService.excluirConta(requestValida, tokenJWT);

        // ASSERT
        ArgumentCaptor<Usuaria> captor = ArgumentCaptor.forClass(Usuaria.class);
        verify(tokenConfirmacaoRepository).deleteByUsuaria(captor.capture());
        assertEquals(usuariaAutenticada.getId(), captor.getValue().getId());
    }

    @Test
    @DisplayName("✅ Deve chamar logout para invalidar JWT")
    void testeInvalidacaoJWT() {
        // ARRANGE
        autenticarUsuaria();
        when(passwordEncoder.matches("senha123", usuariaAutenticada.getPassword()))
                .thenReturn(true);
        when(relatoRepository.findByUsuaria(usuariaAutenticada, Pageable.unpaged()))
                .thenReturn(new PageImpl<>(new ArrayList<>()));

        // ACT
        usuariaService.excluirConta(requestValida, tokenJWT);

        // ASSERT
        verify(logoutService).realizarLogout(tokenJWT);
    }

    // ===================================================================
    // TESTES: Cenários de Erro - Autenticação
    // ===================================================================

    @Test
    @DisplayName("❌ Deve lançar exceção quando usuária não está autenticada (null)")
    void testeExcluirSemAutenticacao_Null() {
        // ARRANGE
        SecurityContextHolder.getContext().setAuthentication(null);

        // ACT & ASSERT
        RegraNegocioException exception = assertThrows(
                RegraNegocioException.class,
                () -> usuariaService.excluirConta(requestValida, tokenJWT)
        );
        assertEquals("Autenticação inválida", exception.getMessage());
    }

    @Test
    @DisplayName("❌ Deve lançar exceção quando principal não é Usuaria")
    void testeExcluirComAuthInvalidaType() {
        // ARRANGE
        var auth = new UsernamePasswordAuthenticationToken("usuario", "senha", new ArrayList<>());
        SecurityContextHolder.getContext().setAuthentication(auth);

        // ACT & ASSERT
        RegraNegocioException exception = assertThrows(
                RegraNegocioException.class,
                () -> usuariaService.excluirConta(requestValida, tokenJWT)
        );
        assertEquals("Autenticação inválida", exception.getMessage());
    }

    // ===================================================================
    // TESTES: Cenários de Erro - Validação de Senha
    // ===================================================================

    @Test
    @DisplayName("❌ Deve lançar exceção quando senha está incorreta")
    void testeExcluirComSenhaIncorreta() {
        // ARRANGE
        autenticarUsuaria();
        when(passwordEncoder.matches("senhaErrada", usuariaAutenticada.getPassword()))
                .thenReturn(false);

        ExcluirContaRequest requestSenhaErrada = new ExcluirContaRequest("senhaErrada", "Motivo");

        // ACT & ASSERT
        RegraNegocioException exception = assertThrows(
                RegraNegocioException.class,
                () -> usuariaService.excluirConta(requestSenhaErrada, tokenJWT)
        );
        assertEquals("Senha incorreta. Tente novamente", exception.getMessage());
        
        // Verificar que nenhuma operação foi executada
        verify(tokenConfirmacaoRepository, never()).deleteByUsuaria(any());
        verify(usuariaRepository, never()).save(any());
    }

    @Test
    @DisplayName("❌ Não deve salvar usuária quando senha está incorreta")
    void testeNaoSalvaQuandoSenhaIncorreta() {
        // ARRANGE
        autenticarUsuaria();
        when(passwordEncoder.matches("senhaErrada", usuariaAutenticada.getPassword()))
                .thenReturn(false);

        ExcluirContaRequest requestSenhaErrada = new ExcluirContaRequest("senhaErrada", "Motivo");

        // ACT
        try {
            usuariaService.excluirConta(requestSenhaErrada, tokenJWT);
        } catch (RegraNegocioException e) {
            // Esperado
        }

        // ASSERT - Verificar que usuario.save() não foi chamado
        verify(usuariaRepository, never()).save(usuariaAutenticada);
    }

    // ===================================================================
    // TESTES: Comportamento após exclusão
    // ===================================================================

    @Test
    @DisplayName("✅ Usuária excluída não pode fazer login (isEnabled retorna false)")
    void testeUsuariaExcluidaNaoConsegueFazerLogin() {
        // ARRANGE
        autenticarUsuaria();
        when(passwordEncoder.matches("senha123", usuariaAutenticada.getPassword()))
                .thenReturn(true);
        when(relatoRepository.findByUsuaria(usuariaAutenticada, Pageable.unpaged()))
                .thenReturn(new PageImpl<>(new ArrayList<>()));

        // ACT
        usuariaService.excluirConta(requestValida, tokenJWT);

        // ASSERT - Verificar que isEnabled() retorna false
        assertFalse(usuariaAutenticada.isEnabled(), 
                "Usuária com status EXCLUIDA deve retornar false em isEnabled()");
    }

    // ===================================================================
    // TESTES: Métodos de Listagem e Busca
    // ===================================================================

    @Test
    @DisplayName("✅ Listar mulheres deve excluir contas excluídas")
    void testeListarMulheresExcluiExcluidas() {
        // ARRANGE
        Usuaria ativa = criarUsuariaComStatus("Maria", StatusConta.ATIVA);
        Usuaria excluida = criarUsuariaComStatus("Excluída", StatusConta.EXCLUIDA);
        
        List<Usuaria> usuarias = List.of(ativa); // Sem a excluida
        Page<Usuaria> page = new PageImpl<>(usuarias);
        
        when(usuariaRepository.findByStatusContaNot(eq(StatusConta.EXCLUIDA), any(Pageable.class)))
                .thenReturn(page);

        // ACT
        PaginacaoDTO<UsuariaDTO> resultado = usuariaService.listarMulheres("", 0, 10, "id", "asc");

        // ASSERT
        assertEquals(1, resultado.getConteudo().size());
        assertEquals("Maria", resultado.getConteudo().get(0).nome());
        verify(usuariaRepository).findByStatusContaNot(eq(StatusConta.EXCLUIDA), any(Pageable.class));
    }

    @Test
    @DisplayName("✅ Retornar mulher não deve retornar conta excluída")
    void testeRetornarMulherNaoRetornaExcluida() {
        // ARRANGE
        Usuaria excluida = criarUsuariaComStatus("Excluída", StatusConta.EXCLUIDA);
        when(usuariaRepository.findById(excluida.getId()))
                .thenReturn(Optional.of(excluida));

        // ACT
        ResponseEntity<UsuariaDTO> resultado = usuariaService.retornarMulher(excluida.getId());

        // ASSERT
        assertEquals(404, resultado.getStatusCode().value(),
                "Deve retornar 404 quando usuária está excluída");
    }

    @Test
    @DisplayName("✅ Retornar mulher deve retornar ativa")
    void testeRetornarMulherRetornaAtiva() {
        // ARRANGE
        Usuaria ativa = criarUsuariaComStatus("Maria", StatusConta.ATIVA);
        when(usuariaRepository.findById(ativa.getId()))
                .thenReturn(Optional.of(ativa));

        // ACT
        ResponseEntity<UsuariaDTO> resultado = usuariaService.retornarMulher(ativa.getId());

        // ASSERT
        assertEquals(200, resultado.getStatusCode().value());
        assertNotNull(resultado.getBody());
        assertEquals("Maria", resultado.getBody().nome());
    }

    // ===================================================================
    // MÉTODOS AUXILIARES
    // ===================================================================

    private void autenticarUsuaria() {
        var auth = new UsernamePasswordAuthenticationToken(
                usuariaAutenticada,
                usuariaAutenticada.getPassword(),
                new ArrayList<>()
        );
        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    private Usuaria criarUsuariaComStatus(String nome, StatusConta status) {
        Usuaria usuaria = new Usuaria(
                nome,
                "98765432100",
                nome.toLowerCase() + "@example.com",
                "senhaHash",
                "11987654321",
                "Bio",
                "https://foto.com",
                true,
                LocalDate.of(1990, 1, 1)
        );
        usuaria.setId(UUID.randomUUID().toString());
        usuaria.setStatusConta(status);
        usuaria.setDataCadastro(LocalDateTime.now(ZoneId.of("America/Sao_Paulo")));
        usuaria.setModificacaoConta(LocalDateTime.now(ZoneId.of("America/Sao_Paulo")));
        return usuaria;
    }
}
