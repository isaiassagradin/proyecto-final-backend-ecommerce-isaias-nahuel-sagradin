package com.talentotech.ecommerce.repository;

import com.talentotech.ecommerce.model.Carrito;
import com.talentotech.ecommerce.model.EstadoCarrito;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CarritoRepository
        extends JpaRepository<Carrito, Long> {

    Optional<Carrito> findByUsuarioIdAndEstado(
            Long usuarioId,
            EstadoCarrito estado
    );
}