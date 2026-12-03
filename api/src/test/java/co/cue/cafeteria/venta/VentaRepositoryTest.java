package co.cue.cafeteria.venta;

import static org.assertj.core.api.Assertions.assertThat;

import co.cue.cafeteria.producto.Categoria;
import co.cue.cafeteria.producto.Producto;
import co.cue.cafeteria.producto.ProductoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

@DataJpaTest
class VentaRepositoryTest {
    @Autowired private VentaRepository ventas;
    @Autowired private ProductoRepository productos;

    @Test
    void agrupaUnidadesYTotalesPorProducto() {
        Producto capuchino = productos.save(new Producto("Capuchino", Categoria.BEBIDA, 5500, 20));
        Producto pandebono = productos.save(new Producto("Pandebono", Categoria.PANADERIA, 2500, 20));
        ventas.save(new Venta(capuchino, 3, 16500));
        ventas.save(new Venta(capuchino, 2, 11000));
        ventas.save(new Venta(pandebono, 12, 27000));

        assertThat(ventas.totalesPorProducto())
                .containsExactly(new TotalPorProducto("Capuchino", 5, 27500),
                        new TotalPorProducto("Pandebono", 12, 27000));
    }
}
