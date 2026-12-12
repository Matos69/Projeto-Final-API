package br.edu.ifsp.gruengs.rateio.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record RateioResponseDTO(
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
