/*
package br.com.together.controller;

import br.com.together.dto.PaginacaoDTO;
import br.com.together.dto.RotaProximaDTO;
import br.com.together.model.StatusRota;
import br.com.together.model.VisibilidadeRota;
import br.com.together.service.RotaService;
import br.com.together.service.rota.VisualizarRotasProximasService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.OffsetDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class RotaControllerFiltroTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private RotaService rotaService;

    @MockBean
    private VisualizarRotasProximasService visualizarRotasProximasService;

    @Test
    void deveRetornar401_quandoUsuariaNaoAutenticadaTentarFiltrarRotas() throws Exception {
        mockMvc.perform(get("/routes/nearby")
                        .param("latitude", "-8.05")
                        .param("longitude", "-34.88")
                        .param("raio", "5000"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser
    void deveRetornar400_quandoParametrosInvalidosOuFaltantes() throws Exception {
        mockMvc.perform(get("/routes/nearby")
                        .param("raio", "5000"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    void deveRetornar400_quandoRaioExcederLimite() throws Exception {
        mockMvc.perform(get("/routes/nearby")
                        .param("latitude", "-8.05")
                        .param("longitude", "-34.88")
                        .param("raio", "999999"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    void deveRetornarIntegracaoRealComContratoJsonValido_quandoRotasForemEncontradas() throws Exception {
        // Construtor com 14 parâmetros exatos de acordo com o seu DTO
        RotaProximaDTO dtoSimulado = new RotaProximaDTO(
                "id-123", "Rota para Faculdade", null, null, null, "Origem Teste", "Destino Teste",
                OffsetDateTime.now(), 30, 2.5, 1.0, 5,
                VisibilidadeRota.ABERTA, StatusRota.CRIADA
        );
        
        PaginacaoDTO<RotaProximaDTO> respostaPaginada = new PaginacaoDTO<>(
                List.of(dtoSimulado), 0, 1, 1L, 20, true
        );

        when(visualizarRotasProximasService.buscarRotasProximas(any())).thenReturn(respostaPaginada);

        mockMvc.perform(get("/routes/nearby")
                        .param("latitude", "-8.05")
                        .param("longitude", "-34.88")
                        .param("raio", "5000")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items").isArray())
                .andExpect(jsonPath("$.items[0].id").value("id-123"))
                .andExpect(jsonPath("$.items[0].nome").value("Rota para Faculdade"))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(20))
                .andExpect(jsonPath("$.totalItems").value(1));
    }

    @Test
    @WithMockUser
    void deveRetornarEstruturaJsonParaVazio_quandoNenhumaRotaForEncontrada() throws Exception {
        when(visualizarRotasProximasService.buscarRotasProximas(any()))
                .thenThrow(new br.com.together.exception.RegraNegocioException("Nenhuma rota encontrada para os filtros selecionados"));

        mockMvc.perform(get("/routes/nearby")
                        .param("latitude", "-8.05")
                        .param("longitude", "-34.88")
                        .param("raio", "5000")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensagem").value("Nenhuma rota encontrada para os filtros selecionados"))
                .andExpect(jsonPath("$.items").isArray())
                .andExpect(jsonPath("$.items").isEmpty());
    }
}
*/