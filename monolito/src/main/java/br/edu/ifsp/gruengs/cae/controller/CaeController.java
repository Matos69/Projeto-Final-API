package br.edu.ifsp.gruengs.cae.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Endpoint dummy do Bounded Context {@code cae} (JSON fixo de indicadores institucionais, conforme Critério 3.1).
 */
@RestController
@RequestMapping("/api/cae")
public class CaeController {

    @GetMapping("/indicadores")
    public ResponseEntity<Map<String, Object>> obterIndicadores() {
        return ResponseEntity.ok(Map.of(
                "campus", "IFSP Câmpus Guarulhos",
                "setor", "Coordenadoria de Apoio ao Ensino (CAE)",
                "estudantesAtivos", 312,
                "viagensConcluidasMes", 148,
                "taxaOcupacaoMedia", 3.4,
                "co2EvitadoKg", 642.5,
                "conformidadeSolidaria", true
        ));
    }
}
