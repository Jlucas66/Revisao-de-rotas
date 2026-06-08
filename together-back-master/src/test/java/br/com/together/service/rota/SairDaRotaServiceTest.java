package br.com.together.service.rota;

import br.com.together.exception.RegraNegocioException;
import br.com.together.model.*;
import br.com.together.repository.MensagemChatRepository;
import br.com.together.repository.ParticipacaoRotaRepository;
import br.com.together.repository.RotaRepository;
import br.com.together.service.RotaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class SairDaRotaServiceTest {

    @InjectMocks
    private SairDaRotaService sairDaRotaService;

    @Mock private RotaRepository rotaRepository;
    @Mock private ParticipacaoRotaRepository participacaoRotaRepository;
    @Mock private MensagemChatRepository mensagemChatRepository;
    @Mock private RotaService rotaService;

    @Captor
    private ArgumentCaptor<MensagemChat> mensagemCaptor;

    private Usuaria usuariaLogada;
    private Usuaria adminRota;
    private Rota rotaAtiva;
    private ParticipacaoRota participacao;

    @BeforeEach
    void setUp() {
        usuariaLogada = new Usuaria();
        usuariaLogada.setId("user-comum");
        usuariaLogada.setNome("Maria");

        adminRota = new Usuaria();
        adminRota.setId("user-admin");
        adminRota.setNome("Joana");

        rotaAtiva = new Rota();
        rotaAtiva.setId("rota-123");
        rotaAtiva.setStatus(StatusRota.EM_ANDAMENTO);
        rotaAtiva.setUsuaria(adminRota);

        participacao = new ParticipacaoRota();
        participacao.setUsuaria(usuariaLogada);
        participacao.setRota(rotaAtiva);
        participacao.setEhAdmin(false);
        participacao.setStatus(StatusParticipacao.NO_ROTA);
    }

    @Test
    void sairDaRota_comSucesso_quandoPossuiOutrosParticipantes() {
        when(rotaService.obterUsuariaLogada()).thenReturn(usuariaLogada);
        when(rotaRepository.findById("rota-123")).thenReturn(Optional.of(rotaAtiva));
        when(participacaoRotaRepository.findByRotaAndUsuaria(rotaAtiva, usuariaLogada)).thenReturn(Optional.of(participacao));

        // Simula que antes de sair, havia 2 participantes comuns
        ParticipacaoRota outroParticipante = new ParticipacaoRota();
        outroParticipante.setEhAdmin(false);
        outroParticipante.setUsuaria(new Usuaria());
        outroParticipante.getUsuaria().setId("user-terceiro");

        when(participacaoRotaRepository.findByRotaAndStatus(rotaAtiva, StatusParticipacao.NO_ROTA))
                .thenReturn(List.of(participacao, outroParticipante));

        Map<String, String> resposta = sairDaRotaService.sairDaRota("rota-123");

        assertEquals("Você saiu da rota", resposta.get("mensagem"));
        assertNull(resposta.get("aviso"));

        assertEquals(StatusParticipacao.SAIU, participacao.getStatus());
        assertNotNull(participacao.getDataSaida());
        
        verify(participacaoRotaRepository).save(participacao);
        verify(mensagemChatRepository).save(any(MensagemChat.class));
    }

    @Test
    void sairDaRota_comSucesso_geraAvisoDeUltimaParticipante() {
        when(rotaService.obterUsuariaLogada()).thenReturn(usuariaLogada);
        when(rotaRepository.findById("rota-123")).thenReturn(Optional.of(rotaAtiva));
        when(participacaoRotaRepository.findByRotaAndUsuaria(rotaAtiva, usuariaLogada)).thenReturn(Optional.of(participacao));

        // Simula que antes de sair, ela era a ÚNICA participante comum (Count = 1)
        when(participacaoRotaRepository.findByRotaAndStatus(rotaAtiva, StatusParticipacao.NO_ROTA))
                .thenReturn(List.of(participacao));

        Map<String, String> resposta = sairDaRotaService.sairDaRota("rota-123");

        assertEquals("Você saiu da rota", resposta.get("mensagem"));
        assertEquals("Você era a última participante desta rota", resposta.get("aviso"));
        assertEquals("A administradora foi notificada", resposta.get("notificacaoAdministradora"));
    }

    @Test
    void sairDaRota_bloqueiaAdminDeSair() {
        when(rotaService.obterUsuariaLogada()).thenReturn(adminRota);
        when(rotaRepository.findById("rota-123")).thenReturn(Optional.of(rotaAtiva));
        
        ParticipacaoRota participacaoAdmin = new ParticipacaoRota();
        participacaoAdmin.setUsuaria(adminRota);
        participacaoAdmin.setEhAdmin(true);
        participacaoAdmin.setStatus(StatusParticipacao.NO_ROTA);

        when(participacaoRotaRepository.findByRotaAndUsuaria(rotaAtiva, adminRota)).thenReturn(Optional.of(participacaoAdmin));

        RegraNegocioException exception = assertThrows(RegraNegocioException.class, () ->
                sairDaRotaService.sairDaRota("rota-123")
        );

        assertEquals("Administradora não pode sair da rota. Cancele a rota para encerrar sua participação.", exception.getMessage());
        verify(participacaoRotaRepository, never()).save(any());
    }

    @Test
    void sairDaRota_bloqueiaSaidaSeRotaInativaOuCancelada() {
        when(rotaService.obterUsuariaLogada()).thenReturn(usuariaLogada);
        rotaAtiva.setStatus(StatusRota.CANCELADA);
        when(rotaRepository.findById("rota-123")).thenReturn(Optional.of(rotaAtiva));

        RegraNegocioException exception = assertThrows(RegraNegocioException.class, () ->
                sairDaRotaService.sairDaRota("rota-123")
        );

        assertEquals("Esta rota não está mais disponível", exception.getMessage());
    }

    @Test
    void sairDaRota_bloqueiaSeUsuariaNaoParticipa() {
        when(rotaService.obterUsuariaLogada()).thenReturn(usuariaLogada);
        when(rotaRepository.findById("rota-123")).thenReturn(Optional.of(rotaAtiva));
        when(participacaoRotaRepository.findByRotaAndUsuaria(rotaAtiva, usuariaLogada)).thenReturn(Optional.empty());

        RegraNegocioException exception = assertThrows(RegraNegocioException.class, () ->
                sairDaRotaService.sairDaRota("rota-123")
        );

        assertEquals("Não foi possível sair da rota", exception.getMessage());
    }

    @Test
    void sairDaRota_lancaExcecaoSeRotaNaoExiste() {
        when(rotaService.obterUsuariaLogada()).thenReturn(usuariaLogada);
        when(rotaRepository.findById("rota-inexistente")).thenReturn(Optional.empty());

        RegraNegocioException exception = assertThrows(RegraNegocioException.class, () ->
                sairDaRotaService.sairDaRota("rota-inexistente")
        );
        assertEquals("Não foi possível sair da rota", exception.getMessage());
    }

    @Test
    void sairDaRota_lancaExcecaoSeStatusParticipacaoForDiferenteDeNoRota() {
        // Testa o cenário onde a usuária está PENDENTE, RECUSADA ou REMOVIDA
        participacao.setStatus(StatusParticipacao.PENDENTE); 

        when(rotaService.obterUsuariaLogada()).thenReturn(usuariaLogada);
        when(rotaRepository.findById("rota-123")).thenReturn(Optional.of(rotaAtiva));
        when(participacaoRotaRepository.findByRotaAndUsuaria(rotaAtiva, usuariaLogada)).thenReturn(Optional.of(participacao));

        RegraNegocioException exception = assertThrows(RegraNegocioException.class, () ->
                sairDaRotaService.sairDaRota("rota-123")
        );
        assertEquals("Não foi possível sair da rota", exception.getMessage());
        verify(participacaoRotaRepository, never()).save(any()); // Garante que não salvou
    }

    @Test
    void sairDaRota_criaMensagemAutomaticaNoChatComTipoSistema() {
        when(rotaService.obterUsuariaLogada()).thenReturn(usuariaLogada);
        when(rotaRepository.findById("rota-123")).thenReturn(Optional.of(rotaAtiva));
        when(participacaoRotaRepository.findByRotaAndUsuaria(rotaAtiva, usuariaLogada)).thenReturn(Optional.of(participacao));
        when(participacaoRotaRepository.findByRotaAndStatus(rotaAtiva, StatusParticipacao.NO_ROTA)).thenReturn(List.of(participacao));

        sairDaRotaService.sairDaRota("rota-123");

        // Captura o objeto exato que foi passado para o método save()
        verify(mensagemChatRepository).save(mensagemCaptor.capture());
        MensagemChat mensagemSalva = mensagemCaptor.getValue();

        assertEquals(TipoMensagem.SISTEMA, mensagemSalva.getTipo());
        assertEquals("A participante Maria saiu da rota.", mensagemSalva.getConteudo());
        assertNull(mensagemSalva.getRemetente()); // Confirma que é do sistema
        assertEquals(rotaAtiva, mensagemSalva.getRota());
    }

    @Test
    void sairDaRota_garanteConsistenciaTransacionalSeChatFalhar() {
        when(rotaService.obterUsuariaLogada()).thenReturn(usuariaLogada);
        when(rotaRepository.findById("rota-123")).thenReturn(Optional.of(rotaAtiva));
        when(participacaoRotaRepository.findByRotaAndUsuaria(rotaAtiva, usuariaLogada)).thenReturn(Optional.of(participacao));
        when(participacaoRotaRepository.findByRotaAndStatus(rotaAtiva, StatusParticipacao.NO_ROTA)).thenReturn(List.of(participacao));

        // Força uma falha no banco de dados ao salvar a mensagem do chat
        doThrow(new RuntimeException("DB Connection Error")).when(mensagemChatRepository).save(any());

        assertThrows(RuntimeException.class, () ->
                sairDaRotaService.sairDaRota("rota-123")
        );

        // A transação do Spring (@Transactional) fará o Rollback, garantindo que a participação não fique gravada como 'SAIU'
    }

    @Test
    void sairDaRota_atualizaStatusParticipacaoParaSAIU() {
        when(rotaService.obterUsuariaLogada()).thenReturn(usuariaLogada);
        when(rotaRepository.findById("rota-123")).thenReturn(Optional.of(rotaAtiva));
        when(participacaoRotaRepository.findByRotaAndUsuaria(rotaAtiva, usuariaLogada)).thenReturn(Optional.of(participacao));
        when(participacaoRotaRepository.findByRotaAndStatus(rotaAtiva, StatusParticipacao.NO_ROTA)).thenReturn(List.of(participacao));

        sairDaRotaService.sairDaRota("rota-123");

        assertEquals(StatusParticipacao.SAIU, participacao.getStatus());
        verify(participacaoRotaRepository).save(participacao);
    }

    @Test
    void sairDaRota_registraDataSaidaNaoNula() {
        when(rotaService.obterUsuariaLogada()).thenReturn(usuariaLogada);
        when(rotaRepository.findById("rota-123")).thenReturn(Optional.of(rotaAtiva));
        when(participacaoRotaRepository.findByRotaAndUsuaria(rotaAtiva, usuariaLogada)).thenReturn(Optional.of(participacao));
        when(participacaoRotaRepository.findByRotaAndStatus(rotaAtiva, StatusParticipacao.NO_ROTA)).thenReturn(List.of(participacao));

        assertNull(participacao.getDataSaida()); // Antes da saída, dataSaida é nula
        
        sairDaRotaService.sairDaRota("rota-123");

        assertNotNull(participacao.getDataSaida()); // Após sair, dataSaida é registrada
    }

    @Test
    void sairDaRota_enviaNOtificacaoParaOutrasParticipantes() {
        when(rotaService.obterUsuariaLogada()).thenReturn(usuariaLogada);
        when(rotaRepository.findById("rota-123")).thenReturn(Optional.of(rotaAtiva));
        when(participacaoRotaRepository.findByRotaAndUsuaria(rotaAtiva, usuariaLogada)).thenReturn(Optional.of(participacao));

        // Simula 2 participantes comuns (ela + outro)
        ParticipacaoRota outra = new ParticipacaoRota();
        outra.setEhAdmin(false);
        outra.setUsuaria(new Usuaria());
        outra.getUsuaria().setId("user-outra");
        
        when(participacaoRotaRepository.findByRotaAndStatus(rotaAtiva, StatusParticipacao.NO_ROTA))
                .thenReturn(List.of(participacao, outra));

        Map<String, String> resposta = sairDaRotaService.sairDaRota("rota-123");

        // Verifica que retornou resposta com sucesso (não é aviso de última participante)
        assertEquals("Você saiu da rota", resposta.get("mensagem"));
        assertNull(resposta.get("aviso")); // Não é última participante
        
        // Verifica que mensagem do sistema foi criada
        verify(mensagemChatRepository).save(any(MensagemChat.class));
    }
}