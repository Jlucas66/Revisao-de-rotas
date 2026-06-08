package br.com.together.service;

import br.com.together.exception.RegraNegocioException;
import br.com.together.model.TokenBlacklist;
import br.com.together.repository.TokenBlacklistRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LogoutServiceTest {

    @Mock
    private TokenBlacklistRepository tokenBlacklistRepository;

    @Mock
    private TokenLoginService tokenLoginService;

    @InjectMocks
    private LogoutService logoutService;

    private String validToken;
    private String tokenComBearer;
    private LocalDateTime expirationDateTime;

    @BeforeEach
    void setUp() {
        validToken = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIxMjM0NTY3ODkwIiwibmFtZSI6IkpvaG4gRG9lIiwiaWF0IjoxNTE2MjM5MDIyfQ";
        tokenComBearer = "Bearer " + validToken;
        expirationDateTime = LocalDateTime.now(ZoneId.systemDefault()).plusHours(1);
    }

    @Test
    void deveSucederAoRealizarLogoutComTokenValido() {
        // Arrange
        Date expirationDate = new Date();
        when(tokenBlacklistRepository.existsByToken(validToken)).thenReturn(false);
        when(tokenLoginService.extrairDataExpiracao(validToken)).thenReturn(expirationDate);
        when(tokenBlacklistRepository.save(any(TokenBlacklist.class))).thenReturn(new TokenBlacklist());

        // Act
        assertDoesNotThrow(() -> logoutService.realizarLogout(tokenComBearer));

        // Assert
        verify(tokenBlacklistRepository, times(1)).save(any(TokenBlacklist.class));
        verify(tokenLoginService, times(1)).extrairDataExpiracao(validToken);
    }

    @Test
    void deveRelacarExcecaoAoRealizarLogoutComTokenInvalido() {
        // Arrange & Act & Assert
        assertThrows(RegraNegocioException.class, () -> logoutService.realizarLogout("token-invalido"));

        verify(tokenBlacklistRepository, never()).save(any(TokenBlacklist.class));
    }

    @Test
    void deveRelacarExcecaoAoRealizarLogoutComTokenNull() {
        // Arrange & Act & Assert
        assertThrows(RegraNegocioException.class, () -> logoutService.realizarLogout(null));

        verify(tokenBlacklistRepository, never()).save(any(TokenBlacklist.class));
    }

    @Test
    void deveRetornarComIdempotenciaQuandoTokenJaEstaInvalidado() {
        // Arrange
        when(tokenBlacklistRepository.existsByToken(validToken)).thenReturn(true);

        // Act
        assertDoesNotThrow(() -> logoutService.realizarLogout(tokenComBearer));

        // Assert
        verify(tokenBlacklistRepository, times(1)).existsByToken(validToken);
        verify(tokenBlacklistRepository, never()).save(any(TokenBlacklist.class));
        verify(tokenLoginService, never()).extrairDataExpiracao(anyString());
    }

    @Test
    void deveRelacarExcecaoAoNaoConseguirExtrairDataExpiracao() {
        // Arrange
        when(tokenBlacklistRepository.existsByToken(validToken)).thenReturn(false);
        when(tokenLoginService.extrairDataExpiracao(validToken)).thenReturn(null);

        // Act & Assert
        assertThrows(RegraNegocioException.class, () -> logoutService.realizarLogout(tokenComBearer));

        verify(tokenBlacklistRepository, never()).save(any(TokenBlacklist.class));
    }

    @Test
    void deveRetornarFalseParaTokenValido() {
        // Arrange
        when(tokenBlacklistRepository.existsByToken(validToken)).thenReturn(false);

        // Act
        boolean resultado = logoutService.isTokenInvalido(validToken);

        // Assert
        assertFalse(resultado);
        verify(tokenBlacklistRepository, times(1)).existsByToken(validToken);
    }

    @Test
    void deveRetornarTrueParaTokenInvalidado() {
        // Arrange
        when(tokenBlacklistRepository.existsByToken(validToken)).thenReturn(true);

        // Act
        boolean resultado = logoutService.isTokenInvalido(validToken);

        // Assert
        assertTrue(resultado);
        verify(tokenBlacklistRepository, times(1)).existsByToken(validToken);
    }

    @Test
    void deveLimparBlacklistCorretamente() {
        // Arrange
        LocalDateTime dataAtual = LocalDateTime.now(ZoneId.systemDefault());

        // Act
        assertDoesNotThrow(() -> logoutService.limparBlacklist());

        // Assert
        verify(tokenBlacklistRepository, times(1)).deletarTokensExpirados(any(LocalDateTime.class));
    }
}
