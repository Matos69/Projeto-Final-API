package br.edu.ifsp.gruengs.rateio.dto;

import java.time.LocalDateTime;

public record RateioErrorResponseDTO(
        int status,
        String erro,
        String mensagem,
        LocalDateTime timestamp
) {
}
