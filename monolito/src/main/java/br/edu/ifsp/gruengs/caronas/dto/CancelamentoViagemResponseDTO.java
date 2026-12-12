package br.edu.ifsp.gruengs.caronas.dto;

import br.edu.ifsp.gruengs.rateio.dto.EstornoViagemResponseDTO;

import java.time.LocalDateTime;

public record CancelamentoViagemResponseDTO(
        Long viagemId,
        String statusViagem,
        int reservasCanceladas,
        String motivo,
        LocalDateTime canceladaEm,
        EstornoViagemResponseDTO estorno
) {
}
