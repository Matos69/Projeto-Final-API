package br.edu.ifsp.gruengs.rateio;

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
class RateioServiceIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void deveCalcularListarConfirmarPagamentoEEstornarRateio() throws Exception {
        String payload = """
                {
                  "viagemId": 10,
                  "reservaId": 1,
                  "passageiroId": 2,
                  "custoTotalViagem": 30.00,
                  "totalParticipantes": 3
                }
                """;

        MvcResult created = mockMvc.perform(post("/api/rateios/calcular")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.viagemId").value(10))
                .andExpect(jsonPath("$.valorCota").value(10.00))
                .andExpect(jsonPath("$.status").value("PENDENTE"))
                .andReturn();

        JsonNode json = objectMapper.readTree(created.getResponse().getContentAsString());
        long rateioId = json.get("id").asLong();
        assertThat(rateioId).isPositive();

        mockMvc.perform(get("/api/rateios/viagem/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(rateioId))
                .andExpect(jsonPath("$[0].status").value("PENDENTE"));

        mockMvc.perform(post("/api/rateios/{rateioId}/confirmar-pagamento", rateioId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PAGO"));

        mockMvc.perform(post("/api/rateios/{rateioId}/confirmar-pagamento", rateioId))
                .andExpect(status().isConflict());

        mockMvc.perform(post("/api/rateios/viagem/10/estorno"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantidadeEstornada").value(1))
                .andExpect(jsonPath("$.valorTotalEstornado").value(10.00))
                .andExpect(jsonPath("$.status").value("ESTORNADO"));
    }

    @Test
    void deveRetornar404QuandoRateioNaoExisteE400QuandoPayloadInvalido() throws Exception {
        mockMvc.perform(post("/api/rateios/999/confirmar-pagamento"))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/api/rateios/calcular")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"viagemId\":10,\"passageiroId\":2,\"custoTotalViagem\":0,\"totalParticipantes\":0}"))
                .andExpect(status().isBadRequest());
    }
}
