package com.talentotech.ecommerce.service;

import com.talentotech.ecommerce.dto.*;
import com.talentotech.ecommerce.exception.*;
import com.talentotech.ecommerce.model.*;
import com.talentotech.ecommerce.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;

    public PedidoService(
            PedidoRepository pedidoRepository,
            ProductoRepository productoRepository,
            UsuarioRepository usuarioRepository) {

        this.pedidoRepository = pedidoRepository;
        this.productoRepository = productoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    // Crear pedido
    @Transactional
    public PedidoResponse crear(PedidoRequest request) {

        if (request.usuarioId() == null) {
            throw new IllegalArgumentException(
                    "Debe indicar un usuario.");
        }

        Usuario usuario = usuarioRepository
                .findById(request.usuarioId())
                .orElseThrow(() ->
                        new UsuarioNoEncontradoException(
                                "Usuario no encontrado."));

        if (request.detalles() == null ||
                request.detalles().isEmpty()) {

            throw new IllegalArgumentException(
                    "El pedido debe tener al menos un producto.");
        }

        List<Producto> productos = new ArrayList<>();
        List<Long> idsVistos = new ArrayList<>();

        // PASO 1: Validar todos los productos

        for (DetallePedidoRequest item : request.detalles()) {

            if (item == null || item.productoId() == null) {
                throw new IllegalArgumentException(
                        "Debe indicar un producto.");
            }

            if (item.cantidad() <= 0) {
                throw new IllegalArgumentException(
                        "La cantidad debe ser mayor a cero.");
            }

            if (idsVistos.contains(item.productoId())) {
                throw new IllegalArgumentException(
                        "El producto está repetido en el pedido.");
            }

            idsVistos.add(item.productoId());

            Producto producto = productoRepository
                    .findById(item.productoId())
                    .orElseThrow(() ->
                            new ProductoNoEncontradoException(
                                    item.productoId()));

            if (producto.getStock() < item.cantidad()) {
                throw new StockInsuficienteException(
                        "Stock insuficiente para "
                                + producto.getNombre()
                                + ". Disponible: "
                                + producto.getStock()
                                + ". Solicitado: "
                                + item.cantidad());
            }

            productos.add(producto);
        }

        // PASO 2: Construir y guardar el pedido

        Pedido pedido = new Pedido(usuario);

        for (int i = 0; i < productos.size(); i++) {

            Producto producto = productos.get(i);
            int cantidad = request.detalles().get(i).cantidad();

            pedido.agregarDetalle(producto, cantidad);

            producto.setStock(
                    producto.getStock() - cantidad);

            productoRepository.save(producto);
        }

        pedido.setEstado(EstadoPedido.CONFIRMADO);

        pedido = pedidoRepository.save(pedido);

        return armarRespuesta(pedido);
    }

    // Listar todos los pedidos
    @Transactional(readOnly = true)
    public List<PedidoResponse> listarTodos() {

        List<PedidoResponse> respuesta = new ArrayList<>();

        for (Pedido pedido : pedidoRepository.findAll()) {
            respuesta.add(armarRespuesta(pedido));
        }

        return respuesta;
    }

    // Obtener pedido por ID
    @Transactional(readOnly = true)
    public PedidoResponse obtenerPorId(Long id) {

        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() ->
                        new PedidoNoEncontradoException(
                                "Pedido no encontrado: " + id));

        return armarRespuesta(pedido);
    }

    // Convertir entidad en DTO
    private PedidoResponse armarRespuesta(Pedido pedido) {

        List<DetallePedidoResponse> detalles = new ArrayList<>();

        for (DetallePedido detalle : pedido.getDetalles()) {

            detalles.add(new DetallePedidoResponse(
                    detalle.getProducto().getId(),
                    detalle.getProducto().getNombre(),
                    detalle.getCantidad(),
                    detalle.getPrecioUnitario(),
                    detalle.getSubtotal()
            ));
        }

        return new PedidoResponse(
                pedido.getId(),
                pedido.getUsuario().getId(),
                pedido.getFecha(),
                pedido.getEstado(),
                pedido.getTotal(),
                detalles
        );
    }

    @Transactional(readOnly = true)
    public List<PedidoResponse> listarPorUsuario(Long usuarioId) {

        if (!usuarioRepository.existsById(usuarioId)) {
            throw new UsuarioNoEncontradoException(
                    "Usuario no encontrado: " + usuarioId);
        }

        List<PedidoResponse> respuesta = new ArrayList<>();

        for (Pedido pedido : pedidoRepository.findByUsuarioId(usuarioId)) {
            respuesta.add(armarRespuesta(pedido));
        }

        return respuesta;
    }

    private boolean esTransicionValida(
            EstadoPedido actual,
            EstadoPedido nuevo) {

        return switch (actual) {

            case CONFIRMADO ->
                    nuevo == EstadoPedido.ENVIADO ||
                            nuevo == EstadoPedido.CANCELADO;

            case ENVIADO ->
                    nuevo == EstadoPedido.ENTREGADO;

            default -> false;
        };
    }

    @Transactional
    public PedidoResponse actualizarEstado(
            Long id, EstadoPedido nuevoEstado) {

        if (nuevoEstado == null) {
            throw new IllegalArgumentException(
                    "Debe indicar un estado.");
        }

        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() ->
                        new PedidoNoEncontradoException(
                                "Pedido no encontrado: " + id));

        EstadoPedido estadoActual = pedido.getEstado();

        if (!esTransicionValida(estadoActual, nuevoEstado)) {
            throw new IllegalArgumentException(
                    "No se puede cambiar el estado de "
                            + estadoActual + " a " + nuevoEstado);
        }

        // Restituir stock si se cancela el pedido
        if (nuevoEstado == EstadoPedido.CANCELADO) {

            for (DetallePedido detalle : pedido.getDetalles()) {

                Producto producto = detalle.getProducto();

                producto.setStock(
                        producto.getStock() + detalle.getCantidad());

                productoRepository.save(producto);
            }
        }

        pedido.setEstado(nuevoEstado);

        pedidoRepository.save(pedido);

        return armarRespuesta(pedido);
    }

}