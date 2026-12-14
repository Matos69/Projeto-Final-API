package br.edu.ifsp.gruengs;

import br.edu.ifsp.gruengs.rateio.acl.RateioAclTranslator;
import br.edu.ifsp.gruengs.rateio.acl.RateioHttpClientAdapter;
import br.edu.ifsp.gruengs.rateio.dto.CalcularRateioRequestDTO;
import br.edu.ifsp.gruengs.rateio.dto.EstornoViagemResponseDTO;
import br.edu.ifsp.gruengs.rateio.dto.RateioResponseDTO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.client.RestClientTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.client.MockRestServiceServer;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

/**
 * Teste unitário/cliente da ACL usando {@code @RestClientTest} e {@code MockRestServiceServer}
 * para validar contratos HTTP e tolerância a campos desconhecidos sem subir o microsserviço real.
 */
@RestClientTest({RateioHttpClientAdapter.class, RateioAclTranslator.class})
@TestPropertySource(properties = "rateio.service.url=http://localhost:8081")
class RateioHttpClientAdapterAclTest {

    @Autowired
    private RateioHttpClientAdapter adapter;

    @Autowired
    private MockRestServiceServer server;

    @Test
    void deveTraduzirCalcularRateioEIgnorarCamposExtrasExternos() {
        String responseJson = """
                {
                  "id": 1,
                  "viagemId": 10,
                  "reservaId": 1,
                  "passageiroId": 2,
                  "custoTotalViagem": 30.00,
                  "totalParticipantes": 3,
                  "valorCota": 10.00,
                  "status": "PENDENTE",
                  "criadoEm": "2026-12-12T13:45:00",
                  "atualizadoEm": "2026-12-12T13:45:00",
                  "campoExternoExtra": "ignorado-pela-acl"
                }
                """;

        server.expect(requestTo("http://localhost:8081/api/rateios/calcular"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.viagemId").value(10))
                .andExpect(jsonPath("$.reservaId").value(1))
                .andExpect(jsonPath("$.passageiroId").value(2))
                .andRespond(withSuccess(responseJson, MediaType.APPLICATION_JSON));

        RateioResponseDTO dto = adapter.calcularRateio(
                new CalcularRateioRequestDTO(10L, 1L, 2L, new BigDecimal("30.00"), 3)
        );

        assertThat(dto.id()).isEqualTo(1L);
        assertThat(dto.valorCota()).isEqualByComparingTo("10.00");
        assertThat(dto.status()).isEqualTo("PENDENTE");
        server.verify();
    }

    @Test
    void deveTraduzirListarConfirmarPagamentoEEstornarPorViagem() {
        String listaJson = """
                [
                  {
                    "id": 1,
                    "viagemId": 10,
                    "reservaId": 1,
                    "passageiroId": 2,
                    "custoTotalViagem": 30.00,
                    "totalParticipantes": 3,
                    "valorCota": 10.00,
                    "status": "PENDENTE"
                  }
                ]
                """;
        String pagoJson = """
                {
                  "id": 1,
                  "viagemId": 10,
                  "reservaId": 1,
                  "passageiroId": 2,
                  "custoTotalViagem": 30.00,
                  "totalParticipantes": 3,
                  "valorCota": 10.00,
                  "status": "PAGO"
                }
                """;
        String estornoJson = """
                {
                  "viagemId": 10,
                  "quantidadeEstornada": 1,
                  "valorTotalEstornado": 10.00,
                  "status": "ESTORNADO",
                  "rateios": [
                    {
                      "id": 1,
                      "viagemId": 10,
                      "reservaId": 1,
                      "passageiroId": 2,
                      "custoTotalViagem": 30.00,
                      "totalParticipantes": 3,
                      "valorCota": 10.00,
                      "status": "ESTORNADO"
                    }
                  ]
                }
                """;

        server.expect(requestTo("http://localhost:8081/api/rateios/viagem/10"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(listaJson, MediaType.APPLICATION_JSON));

        server.expect(requestTo("http://localhost:8081/api/rateios/1/confirmar-pagamento"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess(pagoJson, MediaType.APPLICATION_JSON));

        server.expect(requestTo("http://localhost:8081/api/rateios/viagem/10/estorno"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess(estornoJson, MediaType.APPLICATION_JSON));

        List<RateioResponseDTO> list = adapter.listarPorViagem(10L);
        RateioResponseDTO pago = adapter.confirmarPagamento(1L);
        EstornoViagemResponseDTO estorno = adapter.estornarPorViagem(10L);

        assertThat(list).hasSize(1);
        assertThat(pago.status()).isEqualTo("PAGO");
        assertThat(estorno.quantidadeEstornada()).isEqualTo(1);
        assertThat(estorno.status()).isEqualTo("ESTORNADO");
        assertThat(estorno.rateios()).hasSize(1);
        server.verify();
    }
}
