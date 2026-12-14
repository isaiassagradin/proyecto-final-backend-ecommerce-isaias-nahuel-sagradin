package com.talentotech.ecommerce.dto;

import java.math.BigDecimal;

public record ProductoRequest(
        String nombre,
        String descripcion,
        BigDecimal precio,
        int stock,
        Long categoriaId,
        String imagenUrl
) {
}