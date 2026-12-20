package com.talentotech.ecommerce.dto;

import com.talentotech.ecommerce.model.EstadoCarrito;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record CarritoResponse(
        Long id,
        Long usuarioId,
        EstadoCarrito estado,
        LocalDateTime fechaCreacion,
        LocalDateTime fechaUltimaActividad,
        List<CarritoItemResponse> items,
        BigDecimal total
) {
}