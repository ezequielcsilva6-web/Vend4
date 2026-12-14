package com.example.projetinho.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class Global {

    @ExceptionHandler({ProdutoException.class, IllegalArgumentException.class})
    public ResponseEntity<Map<String, String>> tratarRequisicaoInvalida(
            RuntimeException erro) {
        return ResponseEntity.badRequest()
                .body(Map.of("message", erro.getMessage()));
    }

    @ExceptionHandler(AsaasIntegrationException.class)
    public ResponseEntity<Map<String, String>> tratarFalhaAsaas(
            AsaasIntegrationException erro) {
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                .body(Map.of("message", erro.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> tratarValidacao(
            MethodArgumentNotValidException erro) {
        String mensagem = erro.getFieldErrors().stream()
                .findFirst()
                .map(fieldError -> fieldError.getDefaultMessage() == null
                        ? "Dados inválidos."
                        : fieldError.getDefaultMessage())
                .orElse("Dados inválidos.");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("message", mensagem));
    }
}
