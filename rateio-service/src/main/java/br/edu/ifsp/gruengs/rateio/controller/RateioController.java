package br.edu.ifsp.gruengs.rateio.controller;

import br.edu.ifsp.gruengs.rateio.dto.CalcularRateioRequestDTO;
import br.edu.ifsp.gruengs.rateio.dto.EstornoViagemResponseDTO;
import br.edu.ifsp.gruengs.rateio.dto.RateioResponseDTO;
import br.edu.ifsp.gruengs.rateio.service.RateioService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
 * Camada de apresentação REST do microsserviço {@code rateio-service} (porta 8081).
 * Expõe o contrato API-First usando exclusivamente DTOs validados e registra logs de rastreamento distribuído.
 */
@RestController
@RequestMapping("/api/rateios")
public class RateioController {

    private static final Logger log = LoggerFactory.getLogger(RateioController.class);

    private final RateioService rateioService;

    public RateioController(RateioService rateioService) {
        this.rateioService = rateioService;
    }

    @PostMapping("/calcular")
    public ResponseEntity<RateioResponseDTO> calcular(@Valid @RequestBody CalcularRateioRequestDTO request) {
        log.info("[rateio-service] POST /api/rateios/calcular viagemId={} reservaId={} passageiroId={}",
                request.viagemId(), request.reservaId(), request.passageiroId());
        RateioResponseDTO response = rateioService.calcularRateio(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/viagem/{viagemId}")
    public ResponseEntity<List<RateioResponseDTO>> listarPorViagem(@PathVariable Long viagemId) {
        log.info("[rateio-service] GET /api/rateios/viagem/{}", viagemId);
        return ResponseEntity.ok(rateioService.listarPorViagem(viagemId));
    }

    @PostMapping("/{rateioId}/confirmar-pagamento")
    public ResponseEntity<RateioResponseDTO> confirmarPagamento(@PathVariable Long rateioId) {
        log.info("[rateio-service] POST /api/rateios/{}/confirmar-pagamento", rateioId);
        return ResponseEntity.ok(rateioService.confirmarPagamento(rateioId));
    }

    @PostMapping("/viagem/{viagemId}/estorno")
    public ResponseEntity<EstornoViagemResponseDTO> estornarPorViagem(@PathVariable Long viagemId) {
        log.info("[rateio-service] POST /api/rateios/viagem/{}/estorno", viagemId);
        return ResponseEntity.ok(rateioService.estornarPorViagem(viagemId));
    }
}
