package co.cue.cafeteria.producto;

import co.cue.cafeteria.comun.NoEncontradoException;
import co.cue.cafeteria.comun.ReglaNegocioException;
import co.cue.cafeteria.config.CafeteriaProperties;
import co.cue.cafeteria.venta.VentaRepository;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ProductoService {

    private final ProductoRepository productos;
    private final VentaRepository ventas;
    private final CafeteriaProperties config;

    public ProductoService(ProductoRepository productos, VentaRepository ventas, CafeteriaProperties config) {
        this.productos = productos;
        this.ventas = ventas;
        this.config = config;
    }

    public List<Producto> listar(Categoria categoria) {
        if (categoria == null) {
            return productos.findAll(Sort.by("id"));
        }
        return productos.findByCategoriaOrderByNombre(categoria);
    }

    public Producto buscar(Long id) {
        return productos.findById(id)
                .orElseThrow(() -> new NoEncontradoException("No existe el producto " + id));
    }

    public List<Producto> stockBajo() {
        return productos.conStockBajo(config.stockMinimo());
    }

    public List<Producto> rango(int minimo, int maximo) {
        if (minimo > maximo) {
            throw new IllegalArgumentException("El precio mínimo no puede ser mayor que el máximo");
        }
        return productos.findByPrecioBetweenOrderByPrecio(minimo, maximo);
    }

    public ResumenInventario resumen() {
        return ResumenInventario.de(productos.findAll());
    }

    @Transactional
    public Producto crear(NuevoProducto datos) {
        if (productos.existsByNombreIgnoreCase(datos.nombre().trim())) {
            throw new ReglaNegocioException("Ya existe un producto llamado " + datos.nombre().trim());
        }
        return productos.save(new Producto(datos.nombre(), datos.categoria(), datos.precio(), datos.stock()));
    }

    @Transactional
    public Producto reponer(Long id, int cantidad) {
        Producto producto = buscar(id);
        producto.reponer(cantidad);
        return producto;
    }

    @Transactional
    public void eliminar(Long id) {
        Producto producto = buscar(id);
        if (ventas.existsByProductoId(id)) {
            throw new ReglaNegocioException(
                    "No se puede eliminar " + producto.getNombre() + ": tiene ventas registradas");
        }
        productos.delete(producto);
    }
}
