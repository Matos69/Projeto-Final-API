package br.edu.ifsp.gruengs.rateio.api;

import br.edu.ifsp.gruengs.rateio.dto.CalcularRateioRequestDTO;
import br.edu.ifsp.gruengs.rateio.dto.EstornoViagemResponseDTO;
import br.edu.ifsp.gruengs.rateio.dto.RateioResponseDTO;

import java.util.List;

/**
 * Porta pública (contrato) do Bounded Context {@code rateio} dentro do monólito.
 * <p>
 * Único ponto de entrada permitido para outros módulos (ex.: {@code caronas}). Essa abstração
 * desacopla o código de negócio da tecnologia de transporte: chamada local em memória (Fase 4)
 * ou cliente HTTP com Camada Anticorrupção via {@code RestClient} (Fase 5).
 */
public interface RateioPort {

    RateioResponseDTO calcularRateio(CalcularRateioRequestDTO request);

    List<RateioResponseDTO> listarPorViagem(Long viagemId);

    RateioResponseDTO confirmarPagamento(Long rateioId);

    EstornoViagemResponseDTO estornarPorViagem(Long viagemId);
}
