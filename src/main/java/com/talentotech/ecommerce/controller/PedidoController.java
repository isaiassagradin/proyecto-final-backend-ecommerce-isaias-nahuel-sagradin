package com.talentotech.ecommerce.controller;

import com.talentotech.ecommerce.dto.PedidoRequest;
import com.talentotech.ecommerce.dto.PedidoResponse;
import com.talentotech.ecommerce.service.PedidoService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @PostMapping
    public ResponseEntity<PedidoResponse> crear(
            @RequestBody PedidoRequest request) {

        PedidoResponse nuevo = pedidoService.crear(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(nuevo);
    }

    @GetMapping
    public ResponseEntity<List<PedidoResponse>> listar() {

        return ResponseEntity.ok(
                pedidoService.listarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PedidoResponse> obtener(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                pedidoService.obtenerPorId(id));
    }
}