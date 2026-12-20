package com.talentotech.ecommerce.model;

import jakarta.persistence.*;

@Entity
@Table(
        name = "carrito_items",
        uniqueConstraints = @UniqueConstraint(
                columnNames = {"carrito_id", "producto_id"}
        )
)
public class CarritoItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "carrito_id", nullable = false)
    private Carrito carrito;

    @ManyToOne(optional = false)
    @JoinColumn(name = "producto_id", nullable = false)
    private Producto producto;

    @Column(nullable = false)
    private int cantidad;

    protected CarritoItem() {
    }

    public CarritoItem(Carrito carrito,
                       Producto producto,
                       int cantidad) {

        this.carrito = carrito;
        this.producto = producto;
        setCantidad(cantidad);
    }

    public Long getId() {
        return id;
    }

    public Carrito getCarrito() {
        return carrito;
    }

    public Producto getProducto() {
        return producto;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {

        if (cantidad <= 0) {
            throw new IllegalArgumentException(
                    "La cantidad debe ser mayor a cero"
            );
        }

        this.cantidad = cantidad;
    }

    void desvincularCarrito() {
        this.carrito = null;
    }

}