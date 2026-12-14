package br.edu.ifsp.gruengs.rateio.acl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Intercepta falhas de comunicação HTTP da ACL com o {@code rateio-service},
 * registrando o stacktrace completo no log do monólito e devolvendo HTTP 502 Bad Gateway.
 */
@RestControllerAdvice
public class RateioAclExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(RateioAclExceptionHandler.class);

    @ExceptionHandler(RateioIntegracaoException.class)
    public ResponseEntity<Map<String, Object>> handleIntegracao(RateioIntegracaoException ex) {
        log.error("[monolito-acl] Falha na integração com rateio-service: {}", ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(Map.of(
                "status", HttpStatus.BAD_GATEWAY.value(),
                "erro", "Falha na integração com rateio-service",
                "mensagem", ex.getMessage(),
                "timestamp", LocalDateTime.now()
        ));
    }
}
