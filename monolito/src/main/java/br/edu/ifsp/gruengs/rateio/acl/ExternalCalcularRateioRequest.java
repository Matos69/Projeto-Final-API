package br.edu.ifsp.gruengs.rateio.acl;

import java.math.BigDecimal;

public record ExternalCalcularRateioRequest(
        Long viagemId,
        Long reservaId,
        Long passageiroId,
        BigDecimal custoTotalViagem,
        Integer totalParticipantes
) {
}
