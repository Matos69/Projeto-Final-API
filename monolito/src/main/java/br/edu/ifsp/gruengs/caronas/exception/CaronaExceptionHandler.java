package br.edu.ifsp.gruengs.caronas.exception;

import br.edu.ifsp.gruengs.caronas.dto.CaronaErrorResponseDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

@RestControllerAdvice(basePackages = "br.edu.ifsp.gruengs.caronas")
public class CaronaExceptionHandler {

    @ExceptionHandler(CaronaNotFoundException.class)
    public ResponseEntity<CaronaErrorResponseDTO> handleNotFound(CaronaNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                new CaronaErrorResponseDTO(
                        HttpStatus.NOT_FOUND.value(),
                        "Recurso não encontrado",
                        ex.getMessage(),
                        LocalDateTime.now()
                )
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<CaronaErrorResponseDTO> handleValidation(MethodArgumentNotValidException ex) {
        String mensagem = ex.getBindingResult().getFieldErrors().stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .collect(Collectors.joining("; "));
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                new CaronaErrorResponseDTO(
                        HttpStatus.BAD_REQUEST.value(),
                        "Erro de validação",
                        mensagem,
                        LocalDateTime.now()
                )
        );
    }
}
