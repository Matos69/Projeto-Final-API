package br.edu.ifsp.gruengs;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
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

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void deveExecutarFluxoCompletoReservaConfirmacaoPagamentoECancelamentoViagem10() throws Exception {
        String reservaPayload = """
                {
                  "viagemId": 10,
                  "passageiroId": 2,
                  "pontoEmbarque": "Centro de Guarulhos",
                  "custoTotalViagem": 30.00,
                  "totalParticipantes": 3
                }
                """;

        MvcResult reservaResult = mockMvc.perform(post("/api/caronas/reservas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reservaPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.viagemId").value(10))
                .andExpect(jsonPath("$.passageiroId").value(2))
                .andExpect(jsonPath("$.status").value("CONFIRMADA"))
                .andExpect(jsonPath("$.rateio.valorCota").value(10.00))
                .andExpect(jsonPath("$.rateio.status").value("PENDENTE"))
                .andReturn();

        JsonNode reservaJson = objectMapper.readTree(reservaResult.getResponse().getContentAsString());
        long rateioId = reservaJson.get("rateio").get("id").asLong();
        assertThat(rateioId).isPositive();

        mockMvc.perform(get("/api/rateios/viagem/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(rateioId))
                .andExpect(jsonPath("$[0].status").value("PENDENTE"));

        mockMvc.perform(post("/api/rateios/{rateioId}/confirmar-pagamento", rateioId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PAGO"));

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

        mockMvc.perform(get("/api/rateios/viagem/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status").value("ESTORNADO"));
    }

    @Test
    void deveExecutarEndpointsDiretosDeRateioECombosDummy() throws Exception {
        String rateioPayload = """
                {
                  "viagemId": 20,
                  "passageiroId": 5,
                  "custoTotalViagem": 25.00,
                  "totalParticipantes": 2
                }
                """;

        mockMvc.perform(post("/api/rateios/calcular")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(rateioPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.valorCota").value(12.50))
                .andExpect(jsonPath("$.status").value("PENDENTE"));

        mockMvc.perform(post("/api/rateios/viagem/20/estorno"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantidadeEstornada").value(1))
                .andExpect(jsonPath("$.valorTotalEstornado").value(12.50))
                .andExpect(jsonPath("$.status").value("ESTORNADO"));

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
