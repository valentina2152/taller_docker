package co.cue.cafeteria.venta;

import co.cue.cafeteria.producto.Producto;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "ventas")
public class Venta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Muchas ventas pertenecen a un producto. En la tabla queda la columna producto_id. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "producto_id", nullable = false)
    private Producto producto;

    @Column(nullable = false)
    private int cantidad;

    @Column(nullable = false)
    private int total;

    @Column(nullable = false)
    private Instant fecha;

    protected Venta() {
    }

    public Venta(Producto producto, int cantidad, int total) {
        this.producto = producto;
        this.cantidad = cantidad;
        this.total = total;
    }

    /** JPA llama este mÃ©todo justo antes del INSERT. */
    @PrePersist
    void antesDeGuardar() {
        this.fecha = Instant.now();
    }

    public Long getId() { return id; }
    public Producto getProducto() { return producto; }
    public int getCantidad() { return cantidad; }
    public int getTotal() { return total; }
    public Instant getFecha() { return fecha; }
}
