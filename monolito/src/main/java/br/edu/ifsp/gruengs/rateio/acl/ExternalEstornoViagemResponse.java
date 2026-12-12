package br.edu.ifsp.gruengs.rateio.acl;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ExternalEstornoViagemResponse(
        Long viagemId,
        int quantidadeEstornada,
        BigDecimal valorTotalEstornado,
        String status,
        List<ExternalRateioResponse> rateios
) {
}
