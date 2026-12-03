package co.cue.cafeteria.venta;

import co.cue.cafeteria.comun.NoEncontradoException;
import co.cue.cafeteria.producto.Producto;
import co.cue.cafeteria.producto.ProductoRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class VentaService {

    private final ProductoRepository productos;
    private final VentaRepository ventas;

    public VentaService(ProductoRepository productos, VentaRepository ventas) {
        this.productos = productos;
        this.ventas = ventas;
    }

    /**
     * Todo el mÃ©todo es una transacciÃ³n: si algo falla, no se descuenta stock ni se guarda la venta.
     * No llamamos productos.save(producto): Hibernate detecta que el stock cambiÃ³ y hace el UPDATE
     * al confirmar la transacciÃ³n ("dirty checking").
     */
    @Transactional
    public Recibo vender(NuevaVenta pedido) {
        Producto producto = productos.findById(pedido.productoId())
                .orElseThrow(() -> new NoEncontradoException("No existe el producto " + pedido.productoId()));

        int total = producto.vender(pedido.cantidad());
        Venta venta = ventas.save(new Venta(producto, pedido.cantidad(), total));

        return new Recibo(venta.getId(), producto.getNombre(), venta.getCantidad(), total, producto.getStock());
    }

    public List<VentaRespuesta> listar() {
        return ventas.findAllByOrderByIdDesc().stream().map(VentaRespuesta::de).toList();
    }

    public List<TotalPorProducto> totalesPorProducto() {
        return ventas.totalesPorProducto();
    }
}
