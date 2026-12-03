package co.cue.cafeteria.producto;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

/** Prueba de la capa de datos: repositorios de verdad contra una base H2 en memoria. */
@DataJpaTest
class ProductoRepositoryTest {

    @Autowired
    private ProductoRepository productos;

    @BeforeEach
    void guardarProductos() {
        productos.saveAll(List.of(
                new Producto("Pandebono", Categoria.PANADERIA, 2500, 30),
                new Producto("Croissant", Categoria.PANADERIA, 4500, 3),
                new Producto("Capuchino", Categoria.BEBIDA, 5500, 0),
                new Producto("Torta de zanahoria", Categoria.POSTRE, 7000, 5)));
    }

    @Test
    void filtrarPorCategoriaOrdenaPorNombre() {
        List<Producto> panaderia = productos.findByCategoriaOrderByNombre(Categoria.PANADERIA);

        assertThat(panaderia).extracting(Producto::getNombre).containsExactly("Croissant", "Pandebono");
    }

    @Test
    void stockBajoIncluyeElLimiteYOrdenaDeMenorAMayor() {
        List<Producto> bajos = productos.conStockBajo(5);

        assertThat(bajos).extracting(Producto::getNombre)
                .containsExactly("Capuchino", "Croissant", "Torta de zanahoria");
    }

    @Test
    void existeIgnorandoMayusculas() {
        assertThat(productos.existsByNombreIgnoreCase("PANDEBONO")).isTrue();
        assertThat(productos.existsByNombreIgnoreCase("BuÃ±uelo")).isFalse();
    }
    @Test
    void rangoIncluyeLosLimitesYOrdenaPorPrecio() {
        productos.deleteAll();
        productos.saveAll(List.of(
                new Producto("A", Categoria.BEBIDA, 2500, 1),
                new Producto("B", Categoria.BEBIDA, 4500, 1),
                new Producto("C", Categoria.BEBIDA, 5500, 1),
                new Producto("D", Categoria.BEBIDA, 7000, 1)));
        assertThat(productos.findByPrecioBetweenOrderByPrecio(4500, 5500))
                .extracting(Producto::getPrecio).containsExactly(4500, 5500);
    }
}
