package br.edu.ifsp.gruengs.caronas.service;

import br.edu.ifsp.gruengs.caronas.dto.CancelamentoViagemResponseDTO;
import br.edu.ifsp.gruengs.caronas.dto.CriarReservaRequestDTO;
import br.edu.ifsp.gruengs.caronas.dto.ReservaResponseDTO;
import br.edu.ifsp.gruengs.caronas.dto.ReservaResumoDTO;
import br.edu.ifsp.gruengs.caronas.exception.CaronaNotFoundException;
import br.edu.ifsp.gruengs.caronas.model.Reserva;
import br.edu.ifsp.gruengs.caronas.repository.ReservaRepository;
import br.edu.ifsp.gruengs.rateio.api.RateioPort;
import br.edu.ifsp.gruengs.rateio.dto.CalcularRateioRequestDTO;
import br.edu.ifsp.gruengs.rateio.dto.EstornoViagemResponseDTO;
import br.edu.ifsp.gruengs.rateio.dto.RateioResponseDTO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CaronaService {

    private final ReservaRepository reservaRepository;
    private final RateioPort rateioPort;

    public CaronaService(ReservaRepository reservaRepository, RateioPort rateioPort) {
        this.reservaRepository = reservaRepository;
        this.rateioPort = rateioPort;
    }

    @Transactional
    public ReservaResponseDTO criarReserva(CriarReservaRequestDTO request) {
        Reserva novaReserva = Reserva.criar(
                request.viagemId(),
                request.passageiroId(),
                request.pontoEmbarque(),
                request.custoTotalViagem(),
                request.totalParticipantes()
        );
        Reserva reservaSalva = reservaRepository.save(novaReserva);

        RateioResponseDTO rateioCalculado = rateioPort.calcularRateio(
                new CalcularRateioRequestDTO(
                        reservaSalva.getViagemId(),
                        reservaSalva.getId(),
                        reservaSalva.getPassageiroId(),
                        reservaSalva.getCustoTotalViagem(),
                        reservaSalva.getTotalParticipantes()
                )
        );

        reservaSalva.vincularRateio(rateioCalculado.id(), rateioCalculado.valorCota());
        reservaRepository.save(reservaSalva);

        return new ReservaResponseDTO(
                reservaSalva.getId(),
                reservaSalva.getViagemId(),
                reservaSalva.getPassageiroId(),
                reservaSalva.getPontoEmbarque(),
                reservaSalva.getStatus().name(),
                reservaSalva.getCriadaEm(),
                rateioCalculado
        );
    }

    @Transactional
    public CancelamentoViagemResponseDTO cancelarViagem(Long viagemId, String motivo) {
        List<Reserva> reservas = reservaRepository.findByViagemId(viagemId);
        int reservasCanceladas = 0;

        for (Reserva reserva : reservas) {
            if (reserva.cancelar()) {
                reservasCanceladas++;
            }
        }
        if (!reservas.isEmpty()) {
            reservaRepository.saveAll(reservas);
        }

        EstornoViagemResponseDTO estorno = rateioPort.estornarPorViagem(viagemId);
        if (reservas.isEmpty() && estorno.quantidadeEstornada() == 0) {
            throw new CaronaNotFoundException("Nenhuma reserva ou rateio encontrado para a viagem " + viagemId);
        }

        String motivoFinal = (motivo == null || motivo.isBlank())
                ? "Cancelamento de viagem solicitado"
                : motivo;

        return new CancelamentoViagemResponseDTO(
                viagemId,
                "CANCELADA",
                reservasCanceladas,
                motivoFinal,
                LocalDateTime.now(),
                estorno
        );
    }

    @Transactional(readOnly = true)
    public List<ReservaResumoDTO> listarReservasPorViagem(Long viagemId) {
        return reservaRepository.findByViagemId(viagemId).stream()
                .map(reserva -> new ReservaResumoDTO(
                        reserva.getId(),
                        reserva.getViagemId(),
                        reserva.getPassageiroId(),
                        reserva.getPontoEmbarque(),
                        reserva.getRateioId(),
                        reserva.getValorCota(),
                        reserva.getStatus().name(),
                        reserva.getCriadaEm()
                ))
                .toList();
    }
}
