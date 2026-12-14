package br.edu.ifsp.gruengs.rateio.exception;

import br.edu.ifsp.gruengs.rateio.dto.RateioErrorResponseDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

/**
 * Traduz exceções de domínio e validação do {@code rateio-service} para respostas HTTP padronizadas (404, 409, 400).
 */
@RestControllerAdvice
public class RateioExceptionHandler {

    @ExceptionHandler(RateioNotFoundException.class)
    public ResponseEntity<RateioErrorResponseDTO> handleNotFound(RateioNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                new RateioErrorResponseDTO(
                        HttpStatus.NOT_FOUND.value(),
                        "Recurso não encontrado",
                        ex.getMessage(),
                        LocalDateTime.now()
                )
        );
    }

    @ExceptionHandler(RateioBusinessException.class)
    public ResponseEntity<RateioErrorResponseDTO> handleBusiness(RateioBusinessException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(
                new RateioErrorResponseDTO(
                        HttpStatus.CONFLICT.value(),
                        "Regra de negócio violada",
                        ex.getMessage(),
                        LocalDateTime.now()
                )
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<RateioErrorResponseDTO> handleValidation(MethodArgumentNotValidException ex) {
        String mensagem = ex.getBindingResult().getFieldErrors().stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .collect(Collectors.joining("; "));
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                new RateioErrorResponseDTO(
                        HttpStatus.BAD_REQUEST.value(),
                        "Erro de validação",
                        mensagem,
                        LocalDateTime.now()
                )
        );
    }
}
