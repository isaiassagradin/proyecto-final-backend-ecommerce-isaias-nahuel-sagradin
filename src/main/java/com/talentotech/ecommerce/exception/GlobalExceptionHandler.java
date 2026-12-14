package com.talentotech.ecommerce.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler({
            ProductoNoEncontradoException.class,
            PedidoNoEncontradoException.class,
            UsuarioNoEncontradoException.class
    })
    public ResponseEntity<Map<String, String>> manejarNoEncontrado(
            RuntimeException ex) {

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("mensaje", ex.getMessage()));
    }

    @ExceptionHandler({
            IllegalArgumentException.class,
            StockInsuficienteException.class
    })
    public ResponseEntity<Map<String, String>> manejarSolicitudInvalida(
            RuntimeException ex) {

        return ResponseEntity.badRequest()
                .body(Map.of("mensaje", ex.getMessage()));
    }
}