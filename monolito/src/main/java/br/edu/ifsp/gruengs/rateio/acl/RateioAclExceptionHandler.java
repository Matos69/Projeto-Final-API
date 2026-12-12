package br.edu.ifsp.gruengs.rateio.acl;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.Map;

@RestControllerAdvice
public class RateioAclExceptionHandler {

    @ExceptionHandler(RateioIntegracaoException.class)
    public ResponseEntity<Map<String, Object>> handleIntegracao(RateioIntegracaoException ex) {
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(Map.of(
                "status", HttpStatus.BAD_GATEWAY.value(),
                "erro", "Falha na integração com rateio-service",
                "mensagem", ex.getMessage(),
                "timestamp", LocalDateTime.now()
        ));
    }
}
