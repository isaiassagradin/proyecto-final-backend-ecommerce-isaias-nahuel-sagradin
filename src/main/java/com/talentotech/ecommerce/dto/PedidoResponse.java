package com.talentotech.ecommerce.dto;

import com.talentotech.ecommerce.model.EstadoPedido;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record PedidoResponse(
        Long id,
        Long usuarioId,
        LocalDateTime fecha,
        EstadoPedido estado,
        BigDecimal total,
        List<DetallePedidoResponse> detalles
) {
}