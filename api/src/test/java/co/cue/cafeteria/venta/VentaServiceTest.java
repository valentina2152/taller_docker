package co.cue.cafeteria.venta;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import co.cue.cafeteria.comun.NoEncontradoException;
import co.cue.cafeteria.comun.ReglaNegocioException;
import co.cue.cafeteria.producto.Categoria;
import co.cue.cafeteria.producto.Producto;
import co.cue.cafeteria.producto.ProductoRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class VentaServiceTest {

    @Mock
    private ProductoRepository productos;

    @Mock
    private VentaRepository ventas;

    /** Mockito crea el servicio y le pasa los dos mocks por el constructor. */
    @InjectMocks
    private VentaService servicio;

    /** Atrapa el objeto que el servicio le pasÃ³ a ventas.save(...) para revisarlo. */
    @Captor
    private ArgumentCaptor<Venta> ventaGuardada;

    @Test
    void venderGuardaLaVentaYDevuelveElRecibo() {
        Producto capuchino = new Producto("Capuchino", Categoria.BEBIDA, 5500, 40);
        when(productos.findById(2L)).thenReturn(Optional.of(capuchino));
        when(ventas.save(any(Venta.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        Recibo recibo = servicio.vender(new NuevaVenta(2L, 3));

        assertThat(recibo.producto()).isEqualTo("Capuchino");
        assertThat(recibo.total()).isEqualTo(16500);
        assertThat(recibo.stockRestante()).isEqualTo(37);

        verify(ventas).save(ventaGuardada.capture());
        assertThat(ventaGuardada.getValue().getProducto()).isSameAs(capuchino);
        assertThat(ventaGuardada.getValue().getCantidad()).isEqualTo(3);
        assertThat(ventaGuardada.getValue().getTotal()).isEqualTo(16500);
    }

    @Test
    void venderUnProductoQueNoExisteNoTocaLasVentas() {
        when(productos.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> servicio.vender(new NuevaVenta(99L, 1)))
                .isInstanceOf(NoEncontradoException.class);
        verifyNoInteractions(ventas);
    }

    @Test
    void sinStockSuficienteNoSeGuardaLaVenta() {
        Producto croissant = new Producto("Croissant", Categoria.PANADERIA, 4500, 2);
        when(productos.findById(5L)).thenReturn(Optional.of(croissant));

        assertThatThrownBy(() -> servicio.vender(new NuevaVenta(5L, 5)))
                .isInstanceOf(ReglaNegocioException.class);
        verify(ventas, never()).save(any());
        assertThat(croissant.getStock()).isEqualTo(2);
    }
}
