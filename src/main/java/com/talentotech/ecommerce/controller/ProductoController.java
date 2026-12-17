package com.talentotech.ecommerce.controller;

import com.talentotech.ecommerce.dto.ProductoRequest;
import com.talentotech.ecommerce.model.Producto;
import com.talentotech.ecommerce.service.ProductoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/productos")
public class ProductoController {

    private final ProductoService productoService;

    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    @GetMapping
    public List<Producto> listarProductos() {
        return productoService.listarProductos();
    }

    @GetMapping("/{id}")
    public Producto buscarPorId(@PathVariable Long id) {
        return productoService.buscarPorId(id);
    }

    @GetMapping("/buscar")
    public List<Producto> buscarPorNombre(
            @RequestParam String nombre) {
        return productoService.buscarPorNombre(nombre);
    }

    @PostMapping
    public ResponseEntity<Producto> crearProducto(
            @RequestBody ProductoRequest datos) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(productoService.crearProducto(datos));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Producto> actualizarProducto(
            @PathVariable Long id,
            @RequestBody ProductoRequest datos) {

        return ResponseEntity.ok(
                productoService.actualizarProducto(id, datos)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarProducto(
            @PathVariable Long id) {

        productoService.eliminarProducto(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/categoria/{categoriaId}")
    public ResponseEntity<List<Producto>> listarPorCategoria(
            @PathVariable Long categoriaId) {

        return ResponseEntity.ok(
                productoService.listarPorCategoria(categoriaId));
    }

    @GetMapping("/inventario/valor")
    public ResponseEntity<BigDecimal> calcularValorInventario() {

        return ResponseEntity.ok(
                productoService.calcularValorInventario());
    }

}