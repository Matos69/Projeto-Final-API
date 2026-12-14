package br.edu.ifsp.gruengs.reputacao.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * Endpoint dummy do Bounded Context {@code reputacao} (JSON fixo sem persistência, conforme Critério 3.1).
 */
@RestController
@RequestMapping("/api/reputacao")
public class ReputacaoController {

    @GetMapping("/{usuarioId}")
    public ResponseEntity<Map<String, Object>> obterReputacao(@PathVariable Long usuarioId) {
        return ResponseEntity.ok(Map.of(
                "usuarioId", usuarioId,
                "notaMedia", 4.9,
                "totalAvaliacoes", 27,
                "indicePontualidade", 0.96,
                "selos", List.of("PONTUAL", "CARONA_SOLIDARIA", "COMUNICACAO_CLARA")
        ));
    }
}
