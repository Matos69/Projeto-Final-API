package br.edu.ifsp.gruengs.caronas.dto;

import br.edu.ifsp.gruengs.rateio.dto.RateioResponseDTO;

import java.time.LocalDateTime;

public record ReservaResponseDTO(
        Long reservaId,
        Long viagemId,
        Long passageiroId,
        String pontoEmbarque,
        String status,
        LocalDateTime criadaEm,
        RateioResponseDTO rateio
) {
}
