package com.talentotech.ecommerce.dto;

public record DetallePedidoRequest(
        Long productoId,
        int cantidad
) {
}