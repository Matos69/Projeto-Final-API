package br.edu.ifsp.gruengs.rateio.service;

import br.edu.ifsp.gruengs.rateio.dto.CalcularRateioRequestDTO;
import br.edu.ifsp.gruengs.rateio.dto.EstornoViagemResponseDTO;
import br.edu.ifsp.gruengs.rateio.dto.RateioResponseDTO;
import br.edu.ifsp.gruengs.rateio.exception.RateioNotFoundException;
import br.edu.ifsp.gruengs.rateio.model.Rateio;
import br.edu.ifsp.gruengs.rateio.repository.RateioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Camada de serviço do contexto {@code rateio}.
 * <p>
 * Coordena transações locais ({@code @Transactional}), persistência no H2 {@code rateiodb}
 * e a conversão DTO ↔ Entidade ({@link #toResponse}), delegando as invariantes à entidade {@link Rateio}.
 */
@Service
public class RateioService {

    private final RateioRepository rateioRepository;

    public RateioService(RateioRepository rateioRepository) {
        this.rateioRepository = rateioRepository;
    }

    @Transactional
    public RateioResponseDTO calcularRateio(CalcularRateioRequestDTO request) {
        Rateio rateio = Rateio.criar(
                request.viagemId(),
                request.reservaId(),
                request.passageiroId(),
                request.custoTotalViagem(),
                request.totalParticipantes()
        );
        Rateio salvo = rateioRepository.save(rateio);
        return toResponse(salvo);
    }

    @Transactional(readOnly = true)
    public List<RateioResponseDTO> listarPorViagem(Long viagemId) {
        return rateioRepository.findByViagemId(viagemId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public RateioResponseDTO confirmarPagamento(Long rateioId) {
        Rateio rateio = rateioRepository.findById(rateioId)
                .orElseThrow(() -> new RateioNotFoundException("Rateio não encontrado para o id: " + rateioId));
        rateio.confirmarPagamento();
        Rateio atualizado = rateioRepository.save(rateio);
        return toResponse(atualizado);
    }

    /** Estorna todos os rateios da viagem de forma idempotente, ignorando os já estornados. */
    @Transactional
    public EstornoViagemResponseDTO estornarPorViagem(Long viagemId) {
        List<Rateio> rateios = rateioRepository.findByViagemId(viagemId);
        if (rateios.isEmpty()) {
            return new EstornoViagemResponseDTO(
                    viagemId,
                    0,
                    BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP),
                    "SEM_RATEIOS",
                    List.of()
            );
        }

        int quantidadeEstornada = 0;
        BigDecimal valorTotalEstornado = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        for (Rateio rateio : rateios) {
            if (rateio.estornar()) {
                quantidadeEstornada++;
                valorTotalEstornado = valorTotalEstornado.add(rateio.getValorCota());
            }
        }

        List<Rateio> salvos = rateioRepository.saveAll(rateios);
        List<RateioResponseDTO> dtos = salvos.stream()
                .map(this::toResponse)
                .toList();

        return new EstornoViagemResponseDTO(
                viagemId,
                quantidadeEstornada,
                valorTotalEstornado,
                "ESTORNADO",
                dtos
        );
    }

    /** Converte a entidade JPA {@link Rateio} no DTO público para nunca vazar o modelo de banco na API. */
    private RateioResponseDTO toResponse(Rateio rateio) {
        return new RateioResponseDTO(
                rateio.getId(),
                rateio.getViagemId(),
                rateio.getReservaId(),
                rateio.getPassageiroId(),
                rateio.getCustoTotalViagem(),
                rateio.getTotalParticipantes(),
                rateio.getValorCota(),
                rateio.getStatus().name(),
                rateio.getCriadoEm(),
                rateio.getAtualizadoEm()
        );
    }
}
