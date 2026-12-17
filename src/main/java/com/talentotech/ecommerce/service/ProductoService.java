package com.talentotech.ecommerce.service;

import com.talentotech.ecommerce.model.Producto;
import com.talentotech.ecommerce.repository.ProductoRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import com.talentotech.ecommerce.exception.ProductoNoEncontradoException;
import com.talentotech.ecommerce.model.Categoria;
import com.talentotech.ecommerce.dto.ProductoRequest;

@Service
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaService categoriaService;

    public ProductoService(
            ProductoRepository productoRepository,
            CategoriaService categoriaService) {

        this.productoRepository = productoRepository;
        this.categoriaService = categoriaService;
    }

    public List<Producto> listarProductos() {
        return productoRepository.findAll();
    }

    public Producto buscarPorId(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() ->
                        new ProductoNoEncontradoException(id));
    }

    public List<Producto> buscarPorNombre(String nombre) {
        return productoRepository
                .findByNombreContainingIgnoreCase(nombre);
    }

    public Producto crearProducto(ProductoRequest datos) {

        Producto producto = new Producto();

        producto.setNombre(datos.nombre());
        producto.setDescripcion(datos.descripcion());
        producto.setPrecio(datos.precio());
        producto.setStock(datos.stock());
        producto.setCategoria(
                validarCategoria(datos.categoriaId())
        );
        producto.setImagenUrl(datos.imagenUrl());

        return productoRepository.save(producto);
    }

    public Producto actualizarProducto(Long id, ProductoRequest datos) {

        Producto producto = buscarPorId(id);

        producto.setNombre(datos.nombre());
        producto.setDescripcion(datos.descripcion());
        producto.setPrecio(datos.precio());
        producto.setStock(datos.stock());
        producto.setCategoria(
                validarCategoria(datos.categoriaId())
        );
        producto.setImagenUrl(datos.imagenUrl());

        return productoRepository.save(producto);
    }

    public void eliminarProducto(Long id) {
        Producto producto = buscarPorId(id);
        productoRepository.delete(producto);
    }

    private Categoria validarCategoria(Long categoriaId) {

        if (categoriaId == null) {
            throw new IllegalArgumentException(
                    "Debe indicar una categoria valida"
            );
        }

        return categoriaService.buscarPorId(categoriaId);
    }

    public List<Producto> listarPorCategoria(Long categoriaId) {

        validarCategoria(categoriaId);

        return productoRepository.findByCategoriaId(categoriaId);
    }

    public BigDecimal calcularValorInventario() {

        BigDecimal total = BigDecimal.ZERO;

        for (Producto producto : productoRepository.findAll()) {

            BigDecimal subtotal = producto.getPrecio()
                    .multiply(BigDecimal.valueOf(producto.getStock()));

            total = total.add(subtotal);
        }

        return total;
    }

}