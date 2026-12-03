package co.cue.cafeteria.venta;

import static org.assertj.core.api.Assertions.assertThat;

import co.cue.cafeteria.producto.Producto;
import co.cue.cafeteria.producto.ProductoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/** Sin @Transactional: cada llamada al servicio confirma (o no) su propia transacciÃ³n, como en producciÃ³n. */
@SpringBootTest
@ActiveProfiles("test")
class VentaTransaccionTest {

    @Autowired
    private VentaService ventas;

    @Autowired
    private ProductoRepository productos;

    @Test
    void laVentaQuedaGuardadaEnLaBaseDeDatos() {
        Producto jugo = productos.findAll().stream()
                .filter(p -> p.getNombre().equals("Jugo de mora"))
                .findFirst().orElseThrow();
        int antes = jugo.getStock();

        ventas.vender(new NuevaVenta(jugo.getId(), 2));

        Producto releido = productos.findById(jugo.getId()).orElseThrow();
        assertThat(releido.getStock()).isEqualTo(antes - 2);
    }
}
