package com.talentotech.ecommerce.dto;

import java.math.BigDecimal;

public record CarritoItemResponse(
        Long productoId,
        String nombreProducto,
        BigDecimal precioUnitario,
        int cantidad,
        BigDecimal subtotal
) {
}