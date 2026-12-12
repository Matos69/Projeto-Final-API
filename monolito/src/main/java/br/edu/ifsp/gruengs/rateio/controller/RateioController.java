package br.edu.ifsp.gruengs.rateio.controller;

import br.edu.ifsp.gruengs.rateio.api.RateioPort;
import br.edu.ifsp.gruengs.rateio.dto.CalcularRateioRequestDTO;
import br.edu.ifsp.gruengs.rateio.dto.EstornoViagemResponseDTO;
import br.edu.ifsp.gruengs.rateio.dto.RateioResponseDTO;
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

@RestController
@RequestMapping("/api/rateios")
public class RateioController {

    private final RateioPort rateioPort;

    public RateioController(RateioPort rateioPort) {
        this.rateioPort = rateioPort;
    }

    @PostMapping("/calcular")
    public ResponseEntity<RateioResponseDTO> calcular(@Valid @RequestBody CalcularRateioRequestDTO request) {
        RateioResponseDTO response = rateioPort.calcularRateio(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/viagem/{viagemId}")
    public ResponseEntity<List<RateioResponseDTO>> listarPorViagem(@PathVariable Long viagemId) {
        return ResponseEntity.ok(rateioPort.listarPorViagem(viagemId));
    }

    @PostMapping("/{rateioId}/confirmar-pagamento")
    public ResponseEntity<RateioResponseDTO> confirmarPagamento(@PathVariable Long rateioId) {
        return ResponseEntity.ok(rateioPort.confirmarPagamento(rateioId));
    }

    @PostMapping("/viagem/{viagemId}/estorno")
    public ResponseEntity<EstornoViagemResponseDTO> estornarPorViagem(@PathVariable Long viagemId) {
        return ResponseEntity.ok(rateioPort.estornarPorViagem(viagemId));
    }
}
