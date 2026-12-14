package com.talentotech.ecommerce.service;

import com.talentotech.ecommerce.model.Categoria;
import com.talentotech.ecommerce.repository.CategoriaRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    public CategoriaService(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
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
}