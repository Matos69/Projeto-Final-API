package br.edu.ifsp.gruengs.identidade.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * Endpoint dummy do Bounded Context {@code identidade} (JSON fixo sem persistência, conforme Critério 3.1).
 */
@RestController
@RequestMapping("/api/identidade")
public class IdentidadeController {

    @GetMapping("/perfil/{id}")
    public ResponseEntity<Map<String, Object>> obterPerfil(@PathVariable Long id) {
        return ResponseEntity.ok(Map.of(
                "id", id,
                "prontuario", "GU3020101",
                "nome", "Estudante IFSP Guarulhos",
                "email", "estudante.gru@ifsp.edu.br",
                "campus", "IFSP Câmpus Guarulhos",
                "papeis", List.of("PASSAGEIRO", "MOTORISTA"),
                "vinculoAtivo", true
        ));
    }
}
