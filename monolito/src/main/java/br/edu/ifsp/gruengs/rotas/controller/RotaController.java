package br.edu.ifsp.gruengs.rotas.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * Endpoint dummy do Bounded Context {@code rotas} (JSON fixo sem persistência, conforme Critério 3.1).
 */
@RestController
@RequestMapping("/api/rotas")
public class RotaController {

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> listarRotas() {
        return ResponseEntity.ok(List.of(
                Map.of(
                        "id", 1L,
                        "origem", "Centro de Guarulhos (Praça Getúlio Vargas)",
                        "destino", "IFSP Câmpus Guarulhos",
                        "distanciaKm", 5.8,
                        "custoEstimado", 18.00
                ),
                Map.of(
                        "id", 2L,
                        "origem", "Estação Guarulhos-Cecap (CPTM)",
                        "destino", "IFSP Câmpus Guarulhos",
                        "distanciaKm", 7.4,
                        "custoEstimado", 24.00
                ),
                Map.of(
                        "id", 3L,
                        "origem", "Shopping Internacional Guarulhos",
                        "destino", "IFSP Câmpus Guarulhos",
                        "distanciaKm", 9.2,
                        "custoEstimado", 30.00
                )
        ));
    }
}
