package br.edu.ifsp.gruengs.rateio.acl;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ExternalRateioResponse(
        Long id,
        Long viagemId,
        Long reservaId,
        Long passageiroId,
        BigDecimal custoTotalViagem,
        Integer totalParticipantes,
        BigDecimal valorCota,
        String status,
        LocalDateTime criadoEm,
        LocalDateTime atualizadoEm
) {
}
