package br.edu.ifsp.gruengs.rateio.acl;

import br.edu.ifsp.gruengs.rateio.api.RateioPort;
import br.edu.ifsp.gruengs.rateio.dto.CalcularRateioRequestDTO;
import br.edu.ifsp.gruengs.rateio.dto.EstornoViagemResponseDTO;
import br.edu.ifsp.gruengs.rateio.dto.RateioResponseDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Arrays;
import java.util.List;

/**
 * Adaptador HTTP com Camada Anticorrupção (ACL) que implementa {@link RateioPort}
 * comunicando-se via {@link RestClient} com o microsserviço {@code rateio-service}.
 */
@Component
public class RateioHttpClientAdapter implements RateioPort {

    private static final Logger log = LoggerFactory.getLogger(RateioHttpClientAdapter.class);

    private final RestClient restClient;
    private final RateioAclTranslator translator;
    private final String rateioServiceUrl;

    /**
     * Construtor com URL externalizada em {@code application.properties} ({@code rateio.service.url}),
     * facilitando a migração futura para Server-Side Service Discovery (ex.: DNS Docker/Kubernetes).
     */
    public RateioHttpClientAdapter(
            RestClient.Builder restClientBuilder,
            RateioAclTranslator translator,
            @Value("${rateio.service.url:http://localhost:8081}") String rateioServiceUrl
    ) {
        this.restClient = restClientBuilder.baseUrl(rateioServiceUrl).build();
        this.translator = translator;
        this.rateioServiceUrl = rateioServiceUrl;
    }

    @Override
    public RateioResponseDTO calcularRateio(CalcularRateioRequestDTO request) {
        log.info("[monolito-acl] Chamando POST {}/api/rateios/calcular para viagemId={} reservaId={}",
                rateioServiceUrl, request.viagemId(), request.reservaId());
        try {
            // Traduz DTO interno para payload externo e executa chamada síncrona HTTP POST
            ExternalCalcularRateioRequest externalRequest = translator.toExternalRequest(request);
            ExternalRateioResponse response = restClient.post()
                    .uri("/api/rateios/calcular")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(externalRequest)
                    .retrieve()
                    .body(ExternalRateioResponse.class);
            return translator.toDomainRateio(response);
        } catch (RestClientException ex) {
            // Converte falhas de rede/HTTP em exceção de integração tratada pela ACL (HTTP 502)
            throw new RateioIntegracaoException("Erro ao calcular rateio no rateio-service: " + ex.getMessage(), ex);
        }
    }

    @Override
    public List<RateioResponseDTO> listarPorViagem(Long viagemId) {
        log.info("[monolito-acl] Chamando GET {}/api/rateios/viagem/{}", rateioServiceUrl, viagemId);
        try {
            ExternalRateioResponse[] response = restClient.get()
                    .uri("/api/rateios/viagem/{viagemId}", viagemId)
                    .retrieve()
                    .body(ExternalRateioResponse[].class);
            if (response == null) {
                return List.of();
            }
            return Arrays.stream(response)
                    .map(translator::toDomainRateio)
                    .toList();
        } catch (RestClientException ex) {
            throw new RateioIntegracaoException("Erro ao listar rateios no rateio-service: " + ex.getMessage(), ex);
        }
    }

    @Override
    public RateioResponseDTO confirmarPagamento(Long rateioId) {
        log.info("[monolito-acl] Chamando POST {}/api/rateios/{}/confirmar-pagamento", rateioServiceUrl, rateioId);
        try {
            ExternalRateioResponse response = restClient.post()
                    .uri("/api/rateios/{rateioId}/confirmar-pagamento", rateioId)
                    .retrieve()
                    .body(ExternalRateioResponse.class);
            return translator.toDomainRateio(response);
        } catch (RestClientException ex) {
            throw new RateioIntegracaoException("Erro ao confirmar pagamento no rateio-service: " + ex.getMessage(), ex);
        }
    }

    @Override
    public EstornoViagemResponseDTO estornarPorViagem(Long viagemId) {
        log.info("[monolito-acl] Chamando POST {}/api/rateios/viagem/{}/estorno", rateioServiceUrl, viagemId);
        try {
            ExternalEstornoViagemResponse response = restClient.post()
                    .uri("/api/rateios/viagem/{viagemId}/estorno", viagemId)
                    .retrieve()
                    .body(ExternalEstornoViagemResponse.class);
            return translator.toDomainEstorno(response);
        } catch (RestClientException ex) {
            throw new RateioIntegracaoException("Erro ao estornar viagem no rateio-service: " + ex.getMessage(), ex);
        }
    }
}
