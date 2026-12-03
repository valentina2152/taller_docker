package co.cue.cafeteria.producto;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

class ResumenInventarioTest {
    @Test
    void listaVaciaQuedaEnCeros() {
        assertThat(ResumenInventario.de(List.of())).isEqualTo(new ResumenInventario(0, 0, 0, 0));
    }

    @Test
    void usaLongParaEvitarDesbordamiento() {
        Producto producto = new Producto("Especial", Categoria.BEBIDA, 2_000_000_000, 2);
        assertThat(ResumenInventario.de(List.of(producto)).valorInventario()).isEqualTo(4_000_000_000L);
    }
}
