package br.edu.ifsp.gruengs;

import br.edu.ifsp.gruengs.rateio.api.RateioPort;
import br.edu.ifsp.gruengs.rateio.dto.CalcularRateioRequestDTO;
import br.edu.ifsp.gruengs.rateio.dto.EstornoViagemResponseDTO;
import br.edu.ifsp.gruengs.rateio.dto.RateioResponseDTO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class FluxoCaronasRateioIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RateioPort rateioPort;

    @Test
    void deveCriarReservaECancelarViagemChamandoRateioPort() throws Exception {
        LocalDateTime agora = LocalDateTime.now();
        RateioResponseDTO rateioPendente = new RateioResponseDTO(
                1L, 10L, 1L, 2L,
                new BigDecimal("30.00"), 3, new BigDecimal("10.00"),
                "PENDENTE", agora, agora
        );
        RateioResponseDTO rateioEstornado = new RateioResponseDTO(
                1L, 10L, 1L, 2L,
                new BigDecimal("30.00"), 3, new BigDecimal("10.00"),
                "ESTORNADO", agora, agora
        );

        when(rateioPort.calcularRateio(any(CalcularRateioRequestDTO.class)))
                .thenReturn(rateioPendente);
        when(rateioPort.estornarPorViagem(10L))
                .thenReturn(new EstornoViagemResponseDTO(
                        10L, 1, new BigDecimal("10.00"), "ESTORNADO", List.of(rateioEstornado)
                ));

        String reservaPayload = """
                {
                  "viagemId": 10,
                  "passageiroId": 2,
                  "pontoEmbarque": "Centro de Guarulhos",
                  "custoTotalViagem": 30.00,
                  "totalParticipantes": 3
                }
                """;

        mockMvc.perform(post("/api/caronas/reservas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reservaPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.viagemId").value(10))
                .andExpect(jsonPath("$.passageiroId").value(2))
                .andExpect(jsonPath("$.status").value("CONFIRMADA"))
                .andExpect(jsonPath("$.rateio.valorCota").value(10.00))
                .andExpect(jsonPath("$.rateio.status").value("PENDENTE"));

        mockMvc.perform(post("/api/caronas/viagens/10/cancelar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"motivo\":\"Imprevisto do motorista\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.viagemId").value(10))
                .andExpect(jsonPath("$.statusViagem").value("CANCELADA"))
                .andExpect(jsonPath("$.reservasCanceladas").value(1))
                .andExpect(jsonPath("$.estorno.quantidadeEstornada").value(1))
                .andExpect(jsonPath("$.estorno.valorTotalEstornado").value(10.00))
                .andExpect(jsonPath("$.estorno.status").value("ESTORNADO"));

        mockMvc.perform(get("/api/caronas/viagens/10/reservas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status").value("CANCELADA"));

        verify(rateioPort).calcularRateio(any(CalcularRateioRequestDTO.class));
        verify(rateioPort).estornarPorViagem(10L);
    }

    @Test
    void naoDeveExporEndpointsDeRateioNoMonolitoEDeveManterEndpointsDummy() throws Exception {
        mockMvc.perform(get("/api/rateios/viagem/10"))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/identidade/perfil/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.campus").value("IFSP Câmpus Guarulhos"));

        mockMvc.perform(get("/api/rotas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].destino").value("IFSP Câmpus Guarulhos"));

        mockMvc.perform(get("/api/reputacao/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.usuarioId").value(1));

        mockMvc.perform(get("/api/cae/indicadores"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.conformidadeSolidaria").value(true));
    }
}
