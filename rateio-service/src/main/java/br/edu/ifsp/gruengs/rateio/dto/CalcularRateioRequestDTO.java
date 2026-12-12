package br.edu.ifsp.gruengs.rateio.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record CalcularRateioRequestDTO(
        @NotNull(message = "viagemId é obrigatório")
        @Positive(message = "viagemId deve ser positivo")
        Long viagemId,

        Long reservaId,

        @NotNull(message = "passageiroId é obrigatório")
        @Positive(message = "passageiroId deve ser positivo")
        Long passageiroId,

        @NotNull(message = "custoTotalViagem é obrigatório")
        @DecimalMin(value = "0.01", message = "custoTotalViagem deve ser maior que zero")
        BigDecimal custoTotalViagem,

        @NotNull(message = "totalParticipantes é obrigatório")
        @Min(value = 1, message = "totalParticipantes deve ser pelo menos 1")
        Integer totalParticipantes
) {
}
