package br.edu.ifsp.gruengs.rateio.dto;

import java.math.BigDecimal;
import java.util.List;

public record EstornoViagemResponseDTO(
        Long viagemId,
        int quantidadeEstornada,
        BigDecimal valorTotalEstornado,
        String status,
        List<RateioResponseDTO> rateios
) {
}
