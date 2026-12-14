package br.edu.ifsp.gruengs.rateio.acl;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;
import java.util.List;

/**
 * Modelo externo de estorno retornado pelo {@code rateio-service} na camada ACL.
 * {@code ignoreUnknown = true} impede quebra caso o contrato externo evolua aditivamente.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ExternalEstornoViagemResponse(
        Long viagemId,
        int quantidadeEstornada,
        BigDecimal valorTotalEstornado,
        String status,
        List<ExternalRateioResponse> rateios
) {
}
