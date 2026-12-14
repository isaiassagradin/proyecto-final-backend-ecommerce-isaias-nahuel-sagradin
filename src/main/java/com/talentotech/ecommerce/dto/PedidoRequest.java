package com.talentotech.ecommerce.dto;

import java.util.List;

public record PedidoRequest(
        Long usuarioId,
        List<DetallePedidoRequest> detalles
) {
}