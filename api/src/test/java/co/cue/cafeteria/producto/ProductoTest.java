package co.cue.cafeteria.producto;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import co.cue.cafeteria.comun.ReglaNegocioException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.params.provider.CsvSource;

/** Pruebas unitarias puras: sin Spring, sin base de datos, solo la clase Producto. */
@DisplayName("Producto")
class ProductoTest {
    @Nested
    @DisplayName("al crearlo")
    class AlCrearlo {
        @Test
        @DisplayName("guarda el nombre sin espacios sobrantes")
        void guardaElNombreSinEspacios() {
            Producto tinto = new Producto("  Tinto  ", Categoria.BEBIDA, 2000, 30);
            assertThat(tinto.getNombre()).isEqualTo("Tinto");
        }

        @Test
        @DisplayName("exige un nombre")
        void exigeUnNombre() {
            assertThatThrownBy(() -> new Producto("   ", Categoria.BEBIDA, 2000, 30))
                    .isInstanceOf(IllegalArgumentException.class).hasMessage("El nombre es obligatorio");
        }

        @ParameterizedTest(name = "rechaza el precio {0}")
        @ValueSource(ints = {0, -100})
        void rechazaPreciosQueNoSonPositivos(int precio) {
            assertThatThrownBy(() -> new Producto("Tinto", Categoria.BEBIDA, precio, 30))
                    .isInstanceOf(IllegalArgumentException.class).hasMessage("El precio debe ser mayor que cero");
        }
    }

    @Nested
    @DisplayName("al venderlo")
    class AlVenderlo {
        private Producto capuchino;

        @BeforeEach
        void prepararCapuchino() {
            capuchino = new Producto("Capuchino", Categoria.BEBIDA, 5500, 10);
        }

        @Test
        @DisplayName("descuenta el stock y devuelve el total")
        void descuentaElStockYDevuelveElTotal() {
            int total = capuchino.vender(3);
            assertThat(total).isEqualTo(16500);
            assertThat(capuchino.getStock()).isEqualTo(7);
        }

        @Test
        @DisplayName("permite vender exactamente todo el stock, y queda agotado")
        void permiteVenderTodoElStock() {
            capuchino.vender(10);
            assertThat(capuchino.getStock()).isZero();
            assertThat(capuchino.isDisponible()).isFalse();
        }

        @Test
        @DisplayName("no permite vender más de lo que hay, y no toca el stock")
        void noPermiteVenderMasDeLoQueHay() {
            assertThatThrownBy(() -> capuchino.vender(11)).isInstanceOf(ReglaNegocioException.class)
                    .hasMessage("Stock insuficiente de Capuchino: hay 10, se pidieron 11");
            assertThat(capuchino.getStock()).isEqualTo(10);
        }

        @ParameterizedTest(name = "rechaza la cantidad {0}")
        @ValueSource(ints = {0, -1, -50})
        void rechazaCantidadesQueNoSonPositivas(int cantidad) {
            assertThatThrownBy(() -> capuchino.vender(cantidad)).isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("La cantidad debe ser mayor que cero");
            assertThat(capuchino.getStock()).isEqualTo(10);
        }

        @ParameterizedTest
        @CsvSource({"9, 49500", "10, 49500", "11, 54450"})
        void aplicaDescuentoDesdeDiezUnidades(int cantidad, int totalEsperado) {
            Producto producto = new Producto("Capuchino", Categoria.BEBIDA, 5500, 20);
            assertThat(producto.vender(cantidad)).isEqualTo(totalEsperado);
        }

        @Test
        void docePandebonosCuestan27000() {
            Producto producto = new Producto("Pandebono", Categoria.PANADERIA, 2500, 20);
            assertThat(producto.vender(12)).isEqualTo(27000);
        }
    }

    @Nested
    @DisplayName("al reponerlo")
    class AlReponerlo {
        @Test
        void sumaLasUnidadesAlStock() {
            Producto producto = new Producto("Croissant", Categoria.PANADERIA, 4500, 15);
            producto.reponer(20);
            assertThat(producto.getStock()).isEqualTo(35);
        }

        @ParameterizedTest
        @ValueSource(ints = {0, -5})
        void rechazaCantidadesQueNoSonPositivas(int cantidad) {
            Producto producto = new Producto("Croissant", Categoria.PANADERIA, 4500, 15);
            assertThatThrownBy(() -> producto.reponer(cantidad))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("La cantidad debe ser mayor que cero");
            assertThat(producto.getStock()).isEqualTo(15);
        }
    }
}
