package br.edu.ifsp.gruengs.caronas.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ReservaResumoDTO(
        Long reservaId,
        Long viagemId,
        Long passageiroId,
        String pontoEmbarque,
        Long rateioId,
        BigDecimal valorCota,
        String status,
        LocalDateTime criadaEm
) {
}
