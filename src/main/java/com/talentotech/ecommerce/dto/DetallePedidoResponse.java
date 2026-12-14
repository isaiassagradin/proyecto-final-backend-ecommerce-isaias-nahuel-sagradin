package com.talentotech.ecommerce.dto;

import java.math.BigDecimal;

public record DetallePedidoResponse(
        Long productoId,
        String nombreProducto,
        int cantidad,
        BigDecimal precioUnitario,
        BigDecimal subtotal
) {
}