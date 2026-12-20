package com.talentotech.ecommerce.service;

import com.talentotech.ecommerce.model.Categoria;
import com.talentotech.ecommerce.repository.CategoriaRepository;
import com.talentotech.ecommerce.repository.ProductoRepository;
import org.springframework.stereotype.Service;


import java.util.List;

@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;

    public CategoriaService(CategoriaRepository categoriaRepository,
                            ProductoRepository productoRepository) {
        this.categoriaRepository = categoriaRepository;
        this.productoRepository = productoRepository;
    }

    public List<Categoria> listarCategorias() {
        return categoriaRepository.findAll();
    }

    public Categoria buscarPorId(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Categoria no encontrada: " + id
                ));
    }

    public Categoria crearCategoria(Categoria categoria) {

        categoria.setNombre(categoria.getNombre());

        if (categoriaRepository.existsByNombreIgnoreCase(
                categoria.getNombre())) {
            throw new IllegalArgumentException(
                    "La categoria ya existe"
            );
        }

        categoria.setId(null);

        return categoriaRepository.save(categoria);
    }

    public Categoria actualizarCategoria(Long id, Categoria datos) {

        Categoria categoria = buscarPorId(id);

        if (datos.getNombre() == null || datos.getNombre().isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre de la categoria es obligatorio");
        }

        String nombre = datos.getNombre().trim();

        if (categoriaRepository.existsByNombreIgnoreCaseAndIdNot(
                nombre, id)) {

            throw new IllegalArgumentException(
                    "Ya existe una categoria con ese nombre");
        }

        categoria.setNombre(nombre);

        return categoriaRepository.save(categoria);
    }

    public void eliminarCategoria(Long id) {

        Categoria categoria = buscarPorId(id);

        if (productoRepository.existsByCategoriaId(id)) {
            throw new IllegalArgumentException(
                    "No se puede eliminar una categoria con productos asociados");
        }

        categoriaRepository.delete(categoria);
    }

}