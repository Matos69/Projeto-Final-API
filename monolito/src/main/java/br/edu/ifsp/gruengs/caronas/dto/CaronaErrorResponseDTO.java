package br.edu.ifsp.gruengs.caronas.dto;

import java.time.LocalDateTime;

public record CaronaErrorResponseDTO(
        int status,
        String erro,
        String mensagem,
        LocalDateTime timestamp
) {
}
