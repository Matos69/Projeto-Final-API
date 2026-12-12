package br.edu.ifsp.gruengs.rateio.api;

import br.edu.ifsp.gruengs.rateio.dto.CalcularRateioRequestDTO;
import br.edu.ifsp.gruengs.rateio.dto.EstornoViagemResponseDTO;
import br.edu.ifsp.gruengs.rateio.dto.RateioResponseDTO;

import java.util.List;

/**
 * Porta pública do Bounded Context {@code rateio}.
 * Único ponto de entrada permitido para outros módulos do monólito (ex.: {@code caronas}).
 */
public interface RateioPort {

    RateioResponseDTO calcularRateio(CalcularRateioRequestDTO request);

    List<RateioResponseDTO> listarPorViagem(Long viagemId);

    RateioResponseDTO confirmarPagamento(Long rateioId);

    EstornoViagemResponseDTO estornarPorViagem(Long viagemId);
}
