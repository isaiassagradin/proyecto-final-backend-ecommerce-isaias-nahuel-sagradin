package com.talentotech.ecommerce.service;

import com.talentotech.ecommerce.dto.*;
import com.talentotech.ecommerce.exception.StockInsuficienteException;
import com.talentotech.ecommerce.model.*;
import com.talentotech.ecommerce.repository.CarritoRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class CarritoService {

    private final CarritoRepository carritoRepository;
    private final UsuarioService usuarioService;
    private final ProductoService productoService;
    private final PedidoService pedidoService;

    public CarritoService(
            CarritoRepository carritoRepository,
            UsuarioService usuarioService,
            ProductoService productoService,
            PedidoService pedidoService) {

        this.carritoRepository = carritoRepository;
        this.usuarioService = usuarioService;
        this.productoService = productoService;
        this.pedidoService = pedidoService;
    }

    @Transactional(readOnly = true)
    public CarritoResponse consultarCarrito(Long usuarioId) {

        usuarioService.buscarPorId(usuarioId);

        return carritoRepository
                .findByUsuarioIdAndEstado(
                        usuarioId, EstadoCarrito.ACTIVO
                )
                .map(this::armarRespuesta)
                .orElseGet(() -> new CarritoResponse(
                        null,
                        usuarioId,
                        null,
                        null,
                        null,
                        List.of(),
                        BigDecimal.ZERO
                ));
    }

    @Transactional
    public CarritoResponse agregarProducto(
            Long usuarioId,
            CarritoItemRequest request) {

        Usuario usuario = usuarioService.buscarPorId(usuarioId);

        if (request.productoId() == null) {
            throw new IllegalArgumentException(
                    "Debe indicar un producto"
            );
        }

        validarCantidad(request.cantidad());

        Producto producto = productoService.buscarPorId(
                request.productoId()
        );

        Carrito carrito = carritoRepository
                .findByUsuarioIdAndEstado(
                        usuarioId, EstadoCarrito.ACTIVO
                )
                .orElseGet(() -> new Carrito(usuario));

        Optional<CarritoItem> itemExistente =
                buscarItem(carrito, producto.getId());

        if (itemExistente.isPresent()) {

            CarritoItem item = itemExistente.get();

            long nuevaCantidad =
                    (long) item.getCantidad() + request.cantidad();

            validarStock(producto, nuevaCantidad);

            item.setCantidad((int) nuevaCantidad);

        } else {

            validarStock(producto, request.cantidad());

            carrito.agregarItem(
                    producto, request.cantidad()
            );
        }

        carrito.registrarActividad();

        return armarRespuesta(
                carritoRepository.save(carrito)
        );
    }

    @Transactional
    public CarritoResponse actualizarCantidad(
            Long usuarioId,
            Long productoId,
            CantidadCarritoRequest request) {

        validarCantidad(request.cantidad());

        Carrito carrito = obtenerCarritoActivo(usuarioId);

        CarritoItem item = obtenerItem(
                carrito, productoId
        );

        validarStock(
                item.getProducto(), request.cantidad()
        );

        item.setCantidad(request.cantidad());

        carrito.registrarActividad();

        return armarRespuesta(
                carritoRepository.save(carrito)
        );
    }

    @Transactional
    public CarritoResponse eliminarProducto(
            Long usuarioId,
            Long productoId) {

        Carrito carrito = obtenerCarritoActivo(usuarioId);

        CarritoItem item = obtenerItem(
                carrito, productoId
        );

        carrito.eliminarItem(item);

        return armarRespuesta(
                carritoRepository.save(carrito)
        );
    }

    private Carrito obtenerCarritoActivo(Long usuarioId) {

        usuarioService.buscarPorId(usuarioId);

        return carritoRepository
                .findByUsuarioIdAndEstado(
                        usuarioId, EstadoCarrito.ACTIVO
                )
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "El usuario no tiene un carrito activo"
                        ));
    }

    private Optional<CarritoItem> buscarItem(
            Carrito carrito, Long productoId) {

        for (CarritoItem item : carrito.getItems()) {

            if (productoId.equals(
                    item.getProducto().getId())) {

                return Optional.of(item);
            }
        }

        return Optional.empty();
    }

    private CarritoItem obtenerItem(
            Carrito carrito, Long productoId) {

        return buscarItem(carrito, productoId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "El producto no se encuentra en el carrito"
                        ));
    }

    private void validarCantidad(int cantidad) {

        if (cantidad <= 0) {
            throw new IllegalArgumentException(
                    "La cantidad debe ser mayor a cero"
            );
        }
    }

    private void validarStock(
            Producto producto, long cantidad) {

        if (cantidad > producto.getStock()) {

            throw new StockInsuficienteException(
                    "Stock insuficiente para "
                            + producto.getNombre()
                            + ". Disponible: "
                            + producto.getStock()
                            + ". Solicitado: "
                            + cantidad
            );
        }
    }

    private CarritoResponse armarRespuesta(Carrito carrito) {

        List<CarritoItemResponse> items =
                new ArrayList<>();

        BigDecimal total = BigDecimal.ZERO;

        for (CarritoItem item : carrito.getItems()) {

            Producto producto = item.getProducto();

            BigDecimal subtotal = producto.getPrecio()
                    .multiply(
                            BigDecimal.valueOf(
                                    item.getCantidad()
                            )
                    );

            total = total.add(subtotal);

            items.add(new CarritoItemResponse(
                    producto.getId(),
                    producto.getNombre(),
                    producto.getPrecio(),
                    item.getCantidad(),
                    subtotal
            ));
        }

        return new CarritoResponse(
                carrito.getId(),
                carrito.getUsuario().getId(),
                carrito.getEstado(),
                carrito.getFechaCreacion(),
                carrito.getFechaUltimaActividad(),
                items,
                total
        );
    }

    @Transactional
    public PedidoResponse confirmarCompra(Long usuarioId) {

        Carrito carrito = obtenerCarritoActivo(usuarioId);

        if (carrito.getItems().isEmpty()) {
            throw new IllegalArgumentException(
                    "El carrito esta vacio"
            );
        }

        List<DetallePedidoRequest> detalles =
                new ArrayList<>();

        for (CarritoItem item : carrito.getItems()) {

            detalles.add(new DetallePedidoRequest(
                    item.getProducto().getId(),
                    item.getCantidad()
            ));
        }

        PedidoRequest request = new PedidoRequest(
                usuarioId,
                detalles
        );

        PedidoResponse pedido = pedidoService.crear(request);

        carrito.marcarConvertido();

        carritoRepository.save(carrito);

        return pedido;
    }

}