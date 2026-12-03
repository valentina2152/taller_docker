package co.cue.cafeteria.producto;

import co.cue.cafeteria.comun.ReglaNegocioException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

@Entity
@Table(name = "productos")
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 60)
    private String nombre;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Categoria categoria;

    /** Precio en pesos, sin decimales. */
    @Column(nullable = false)
    private int precio;

    @Column(nullable = false)
    private int stock;

    /** Hibernate lo incrementa en cada UPDATE; detecta modificaciones simultÃ¡neas. */
    @Version
    private Long version;

    /** JPA necesita un constructor sin argumentos. */
    protected Producto() {
    }

    public Producto(String nombre, Categoria categoria, int precio, int stock) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre es obligatorio");
        }
        if (categoria == null) {
            throw new IllegalArgumentException("La categor\u00EDa es obligatoria");
        }
        if (precio <= 0) {
            throw new IllegalArgumentException("El precio debe ser mayor que cero");
        }
        if (stock < 0) {
            throw new IllegalArgumentException("El stock no puede ser negativo");
        }
        this.nombre = nombre.trim();
        this.categoria = categoria;
        this.precio = precio;
        this.stock = stock;
    }

    /** Registra una venta: descuenta unidades del stock y devuelve el total a cobrar. */
    public int vender(int cantidad) {
        validarCantidad(cantidad);
        if (cantidad > stock) {
            throw new ReglaNegocioException(
                    "Stock insuficiente de " + nombre + ": hay " + stock + ", se pidieron " + cantidad);
        }
        stock -= cantidad;
        int total = cantidad * precio;
        return cantidad >= 10 ? total - total / 10 : total;
    }

    /** Suma unidades al stock cuando llega mercancía. */
    public void reponer(int cantidad) {
        validarCantidad(cantidad);
        stock += cantidad;
    }

    private static void validarCantidad(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero");
        }
    }

    public boolean isDisponible() {
        return stock > 0;
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public Categoria getCategoria() { return categoria; }
    public int getPrecio() { return precio; }
    public int getStock() { return stock; }
}
