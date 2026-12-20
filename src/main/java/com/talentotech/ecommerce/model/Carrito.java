package com.talentotech.ecommerce.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "carritos")
public class Carrito {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoCarrito estado;

    @Column(nullable = false)
    private LocalDateTime fechaCreacion;

    @Column(nullable = false)
    private LocalDateTime fechaUltimaActividad;

    @OneToMany(
            mappedBy = "carrito",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<CarritoItem> items = new ArrayList<>();

    protected Carrito() {
    }

    public Carrito(Usuario usuario) {

        this.usuario = usuario;
        this.estado = EstadoCarrito.ACTIVO;
        this.fechaCreacion = LocalDateTime.now();
        this.fechaUltimaActividad = fechaCreacion;
    }

    public Long getId() {
        return id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public EstadoCarrito getEstado() {
        return estado;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public LocalDateTime getFechaUltimaActividad() {
        return fechaUltimaActividad;
    }

    public List<CarritoItem> getItems() {
        return items;
    }

    public void registrarActividad() {
        this.fechaUltimaActividad = LocalDateTime.now();
    }

    public void marcarConvertido() {

        this.estado = EstadoCarrito.CONVERTIDO;
        registrarActividad();
    }

    public void agregarItem(Producto producto, int cantidad) {

        CarritoItem item = new CarritoItem(
                this, producto, cantidad
        );

        items.add(item);
        registrarActividad();
    }

    public void eliminarItem(CarritoItem item) {

        if (items.remove(item)) {
            item.desvincularCarrito();
            registrarActividad();
        }
    }

}