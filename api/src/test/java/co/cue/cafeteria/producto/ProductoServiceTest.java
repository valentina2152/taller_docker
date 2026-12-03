package co.cue.cafeteria.producto;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import co.cue.cafeteria.comun.NoEncontradoException;
import co.cue.cafeteria.comun.ReglaNegocioException;
import co.cue.cafeteria.config.CafeteriaProperties;
import co.cue.cafeteria.venta.VentaRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** Pruebas unitarias del servicio: los repositorios son dobles creados por Mockito. */
@ExtendWith(MockitoExtension.class)
class ProductoServiceTest {
    @Mock private ProductoRepository productos;
    @Mock private VentaRepository ventas;
    private ProductoService servicio;

    @BeforeEach
    void crearServicio() {
        servicio = new ProductoService(productos, ventas, new CafeteriaProperties(5));
    }

    @Test
    void crearGuardaElProducto() {
        when(productos.existsByNombreIgnoreCase("Tinto")).thenReturn(false);
        when(productos.save(any(Producto.class))).thenAnswer(invocacion -> invocacion.getArgument(0));
        Producto creado = servicio.crear(new NuevoProducto(" Tinto ", Categoria.BEBIDA, 2000, 30));
        assertThat(creado.getNombre()).isEqualTo("Tinto");
        verify(productos).save(any(Producto.class));
    }

    @Test
    void crearConUnNombreRepetidoNoGuardaNada() {
        when(productos.existsByNombreIgnoreCase("Capuchino")).thenReturn(true);
        assertThatThrownBy(() -> servicio.crear(new NuevoProducto("Capuchino", Categoria.BEBIDA, 5500, 10)))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessage("Ya existe un producto llamado Capuchino");
        verify(productos, never()).save(any());
    }

    @Test
    void buscarUnIdQueNoExisteLanzaNoEncontrado() {
        when(productos.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> servicio.buscar(99L)).isInstanceOf(NoEncontradoException.class)
                .hasMessage("No existe el producto 99");
    }

    @Test
    void noSeEliminaUnProductoConVentas() {
        Producto capuchino = new Producto("Capuchino", Categoria.BEBIDA, 5500, 10);
        when(productos.findById(2L)).thenReturn(Optional.of(capuchino));
        when(ventas.existsByProductoId(2L)).thenReturn(true);
        assertThatThrownBy(() -> servicio.eliminar(2L)).isInstanceOf(ReglaNegocioException.class)
                .hasMessage("No se puede eliminar Capuchino: tiene ventas registradas");
        verify(productos, never()).delete(any());
    }

    @Test
    void stockBajoUsaElMinimoConfigurado() {
        servicio.stockBajo();
        verify(productos).conStockBajo(5);
    }

    @Test
    void reponerSumaAlStockDelProducto() {
        Producto producto = new Producto("Croissant", Categoria.PANADERIA, 4500, 15);
        when(productos.findById(5L)).thenReturn(Optional.of(producto));
        assertThat(servicio.reponer(5L, 20).getStock()).isEqualTo(35);
    }

    @Test
    void reponerUnProductoQueNoExisteLanzaNoEncontrado() {
        when(productos.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> servicio.reponer(99L, 20))
                .isInstanceOf(NoEncontradoException.class);
    }

    @Test
    void precioMinimoMayorQueMaximoNoConsultaRepositorio() {
        assertThatThrownBy(() -> servicio.rango(5000, 3000))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("El precio mínimo no puede ser mayor que el máximo");
        verifyNoInteractions(productos);
    }

    @Test
    void calculaElResumenDelInventario() {
        when(productos.findAll()).thenReturn(java.util.List.of(
                new Producto("A", Categoria.BEBIDA, 3500, 2),
                new Producto("B", Categoria.POSTRE, 2000, 0)));
        assertThat(servicio.resumen()).isEqualTo(new ResumenInventario(2, 2, 7000, 1));
    }
}
