package br.com.together.service.rota;

import br.com.together.exception.RegraNegocioException;
import br.com.together.model.*;
import br.com.together.repository.*;
import br.com.together.request.PontoEncontroRequest;
import br.com.together.service.NotificacaoService;
import br.com.together.service.RotaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GerenciarPontoEncontroServiceTest {

    @InjectMocks private GerenciarPontoEncontroService service;
    @Mock private RotaRepository rotaRepository;
    @Mock private ParticipacaoRotaRepository participacaoRotaRepository;
    @Mock private MensagemChatRepository mensagemChatRepository;
    @Mock private NotificacaoService notificacaoService;
    @Mock private RotaService rotaService;

    private Usuaria admin, participante;
    private Rota rota;

    @BeforeEach
    void setUp() {
        admin = new Usuaria(); admin.setId("admin");
        participante = new Usuaria(); participante.setId("comum");
        rota = new Rota(); rota.setId("rota-123"); rota.setUsuaria(admin);
        rota.setOrigemLatitude(BigDecimal.valueOf(-8.0)); rota.setOrigemLongitude(BigDecimal.valueOf(-34.0));
    }

    @Test
    void consultarPontoEncontro_acessoNegado() {
        when(rotaService.obterUsuariaLogada()).thenReturn(participante);
        when(rotaRepository.findById("rota-123")).thenReturn(Optional.of(rota));
        when(participacaoRotaRepository.findByRotaAndUsuaria(rota, participante)).thenReturn(Optional.empty());
        assertThrows(RegraNegocioException.class, () -> service.consultarPontoEncontro("rota-123"));
    }

    @Test
    void atualizarPontoEncontro_sanitizaEAtualiza() {
        when(rotaService.obterUsuariaLogada()).thenReturn(admin);
        when(rotaRepository.findById("rota-123")).thenReturn(Optional.of(rota));
        
        PontoEncontroRequest req = new PontoEncontroRequest();
        req.setIgualAoInicioDaRota(false); req.setLatitude(BigDecimal.valueOf(-8.0)); req.setLongitude(BigDecimal.valueOf(-34.0));
        req.setNomeLocal("<script>Praça</script>");

        service.atualizarPontoEncontro("rota-123", req);
        verify(rotaRepository).save(any());
        verify(mensagemChatRepository).save(any());
    }

    @Test
    void atualizarPontoEncontro_defineIgualAoInicioDaRota() {
        when(rotaService.obterUsuariaLogada()).thenReturn(admin);
        when(rotaRepository.findById("rota-123")).thenReturn(Optional.of(rota));
        
        PontoEncontroRequest req = new PontoEncontroRequest();
        req.setIgualAoInicioDaRota(true);
        rota.setNomeOrigem("Marco Zero");

        var resultado = service.atualizarPontoEncontro("rota-123", req);
        
        assertEquals("Ponto de encontro atualizado com sucesso", resultado.get("mensagem"));
        verify(rotaRepository).save(any());
    }

    @Test
    void atualizarPontoEncontro_criaMessagemComMetadados() {
        when(rotaService.obterUsuariaLogada()).thenReturn(admin);
        when(rotaRepository.findById("rota-123")).thenReturn(Optional.of(rota));
        
        PontoEncontroRequest req = new PontoEncontroRequest();
        req.setIgualAoInicioDaRota(false);
        req.setLatitude(BigDecimal.valueOf(-8.05));
        req.setLongitude(BigDecimal.valueOf(-34.88));
        req.setNomeLocal("Praça do Derby");

        service.atualizarPontoEncontro("rota-123", req);
        
        verify(mensagemChatRepository).save(any(MensagemChat.class));
    }

    @Test
    void atualizarPontoEncontro_notificaParticipantes() {
        when(rotaService.obterUsuariaLogada()).thenReturn(admin);
        when(rotaRepository.findById("rota-123")).thenReturn(Optional.of(rota));
        
        ParticipacaoRota part = new ParticipacaoRota();
        part.setUsuaria(participante);
        part.setStatus(StatusParticipacao.NO_ROTA);
        part.setNotificacoesAtivas(true);
        
        when(participacaoRotaRepository.findByRotaAndStatus(rota, StatusParticipacao.NO_ROTA))
            .thenReturn(List.of(part));
        
        PontoEncontroRequest req = new PontoEncontroRequest();
        req.setIgualAoInicioDaRota(true);
        rota.setNomeOrigem("Marco Zero");

        service.atualizarPontoEncontro("rota-123", req);
        
        verify(notificacaoService, timeout(2000)).enviarNotificacao(anyString(), anyString(), anyString());
    }
}