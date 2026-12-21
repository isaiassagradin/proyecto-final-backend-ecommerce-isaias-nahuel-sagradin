package com.talentotech.ecommerce.controller;

import com.talentotech.ecommerce.dto.CarritoItemRequest;
import com.talentotech.ecommerce.dto.CarritoResponse;
import com.talentotech.ecommerce.dto.CantidadCarritoRequest;
import com.talentotech.ecommerce.service.CarritoService;
import com.talentotech.ecommerce.dto.PedidoResponse;
import org.springframework.http.HttpStatus;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/usuarios/{usuarioId}/carrito")
public class CarritoController {

    private final CarritoService carritoService;

    public CarritoController(CarritoService carritoService) {
        this.carritoService = carritoService;
    }

    @GetMapping
    public ResponseEntity<CarritoResponse> consultarCarrito(
            @PathVariable Long usuarioId) {

        return ResponseEntity.ok(
                carritoService.consultarCarrito(usuarioId)
        );
    }

    @PostMapping
    public ResponseEntity<CarritoResponse> agregarProducto(
            @PathVariable Long usuarioId,
            @RequestBody CarritoItemRequest request) {

        return ResponseEntity.ok(
                carritoService.agregarProducto(
                        usuarioId, request
                )
        );
    }

    @PutMapping("/{productoId}")
    public ResponseEntity<CarritoResponse> actualizarCantidad(
            @PathVariable Long usuarioId,
            @PathVariable Long productoId,
            @RequestBody CantidadCarritoRequest request) {

        return ResponseEntity.ok(
                carritoService.actualizarCantidad(
                        usuarioId, productoId, request
                )
        );
    }

    @DeleteMapping("/{productoId}")
    public ResponseEntity<CarritoResponse> eliminarProducto(
            @PathVariable Long usuarioId,
            @PathVariable Long productoId) {

        return ResponseEntity.ok(
                carritoService.eliminarProducto(
                        usuarioId, productoId
                )
        );
    }

    @PostMapping("/confirmar")
    public ResponseEntity<PedidoResponse> confirmarCompra(
            @PathVariable Long usuarioId) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(carritoService.confirmarCompra(usuarioId));
    }

}