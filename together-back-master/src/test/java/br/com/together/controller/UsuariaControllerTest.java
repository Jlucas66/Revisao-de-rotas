package br.com.together.controller;

import br.com.together.exception.RegraNegocioException;
import br.com.together.model.StatusConta;
import br.com.together.model.Usuaria;
import br.com.together.repository.UsuariaRepository;
import br.com.together.request.ExcluirContaRequest;
import br.com.together.service.LogoutService;
import br.com.together.service.UsuariaService;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("Testes de Integração - UsuariaController DELETE /delete-account")
class UsuariaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private UsuariaService usuariaService;

    @MockitoBean
    private UsuariaRepository usuariaRepository;

    @MockitoBean
    private LogoutService logoutService;

    private Usuaria usuariaAutenticada;
    private String tokenValido;

    @BeforeEach
    void setUp() {
        usuariaAutenticada = new Usuaria(
                "Maria Silva",
                "543.711.620-96",
                "maria@gmail.com",
                "senhaHashada123",
                "(11) 987654321",
                "Bio",
                "https://foto.example.com",
                true,
                LocalDate.of(1995, 5, 15)
        );
        usuariaAutenticada.setId(UUID.randomUUID().toString());
        usuariaAutenticada.setStatusConta(StatusConta.ATIVA);
        usuariaAutenticada.setDataCadastro(LocalDateTime.now(ZoneId.of("America/Sao_Paulo")));
        usuariaAutenticada.setModificacaoConta(LocalDateTime.now(ZoneId.of("America/Sao_Paulo")));

        tokenValido = "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...";

        // injeta a autenticação no contexto do Spring Security
        UsernamePasswordAuthenticationToken auth =
                new UsernamePasswordAuthenticationToken(usuariaAutenticada, null, new ArrayList<>());
        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("✅ DELETE /delete-account deve excluir conta com sucesso")
    void testeDeleteAccountSucesso() throws Exception {
        ExcluirContaRequest request = new ExcluirContaRequest("senha123", "Motivo");

        doNothing().when(usuariaService).excluirConta(any(ExcluirContaRequest.class), any(String.class));

        mockMvc.perform(delete("/usuaria/delete-account")
                        .header("Authorization", tokenValido)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensagem").value("Conta excluída com sucesso."));
    }

    @Test
    @DisplayName("❌ DELETE /delete-account deve retornar erro com token inválido (sem Bearer)")
    void testeDeleteAccountTokenSemBearer() throws Exception {
        ExcluirContaRequest request = new ExcluirContaRequest("senha123", "Motivo");

        mockMvc.perform(delete("/usuaria/delete-account")
                        .header("Authorization", "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("❌ DELETE /delete-account deve retornar erro sem token")
    void testeDeleteAccountSemToken() throws Exception {
        ExcluirContaRequest request = new ExcluirContaRequest("senha123", "Motivo");

        mockMvc.perform(delete("/usuaria/delete-account")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("❌ DELETE /delete-account deve retornar erro com senha faltando")
    void testeDeleteAccountSenhaObrigatoria() throws Exception {
        ExcluirContaRequest request = new ExcluirContaRequest("", "Motivo");

        mockMvc.perform(delete("/usuaria/delete-account")
                        .header("Authorization", tokenValido)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("❌ DELETE /delete-account deve retornar 400 quando senha incorreta")
    void testeDeleteAccountSenhaIncorreta() throws Exception {
        ExcluirContaRequest request = new ExcluirContaRequest("senhaErrada", "Motivo");

        doThrow(new RegraNegocioException("Senha incorreta. Tente novamente"))
                .when(usuariaService).excluirConta(any(ExcluirContaRequest.class), any(String.class));

        mockMvc.perform(delete("/usuaria/delete-account")
                        .header("Authorization", tokenValido)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}