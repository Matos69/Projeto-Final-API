package br.edu.ifsp.gruengs.caronas.controller;

import br.edu.ifsp.gruengs.caronas.dto.CancelamentoViagemResponseDTO;
import br.edu.ifsp.gruengs.caronas.dto.CancelarViagemRequestDTO;
import br.edu.ifsp.gruengs.caronas.dto.CriarReservaRequestDTO;
import br.edu.ifsp.gruengs.caronas.dto.ReservaResponseDTO;
import br.edu.ifsp.gruengs.caronas.dto.ReservaResumoDTO;
import br.edu.ifsp.gruengs.caronas.service.CaronaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Borda REST do Core Domain {@code caronas}.
 * Recebe e devolve exclusivamente DTOs imutáveis validados ({@code @Valid}), sem expor entidades JPA.
 */
@RestController
@RequestMapping("/api/caronas")
public class CaronaController {

    private final CaronaService caronaService;

    public CaronaController(CaronaService caronaService) {
        this.caronaService = caronaService;
    }

    /** Cria uma reserva e aciona o cálculo do rateio via {@code RateioPort}, retornando HTTP 201. */
    @PostMapping("/reservas")
    public ResponseEntity<ReservaResponseDTO> criarReserva(@Valid @RequestBody CriarReservaRequestDTO request) {
        ReservaResponseDTO response = caronaService.criarReserva(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /** Cancela as reservas da viagem informada e solicita o estorno financeiro, retornando HTTP 200. */
    @PostMapping("/viagens/{viagemId}/cancelar")
    public ResponseEntity<CancelamentoViagemResponseDTO> cancelarViagem(
            @PathVariable Long viagemId,
            @RequestBody(required = false) CancelarViagemRequestDTO request
    ) {
        String motivo = request != null ? request.motivo() : null;
        return ResponseEntity.ok(caronaService.cancelarViagem(viagemId, motivo));
    }

    /** Consulta as reservas da viagem no H2 do monólito (útil para auditoria e verificação de rollback). */
    @GetMapping("/viagens/{viagemId}/reservas")
    public ResponseEntity<List<ReservaResumoDTO>> listarReservasPorViagem(@PathVariable Long viagemId) {
        return ResponseEntity.ok(caronaService.listarReservasPorViagem(viagemId));
    }
}
