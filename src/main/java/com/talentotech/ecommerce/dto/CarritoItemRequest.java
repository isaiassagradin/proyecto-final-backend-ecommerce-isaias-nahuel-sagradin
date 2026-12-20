package com.talentotech.ecommerce.dto;

public record CarritoItemRequest(
        Long productoId,
        int cantidad
) {
}