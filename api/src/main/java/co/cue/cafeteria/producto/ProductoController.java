package co.cue.cafeteria.producto;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/productos")
public class ProductoController {

    private final ProductoService servicio;

    public ProductoController(ProductoService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public List<ProductoRespuesta> listar(@RequestParam(required = false) Categoria categoria) {
        return servicio.listar(categoria).stream().map(ProductoRespuesta::de).toList();
    }

    @GetMapping("/rango")
    public List<ProductoRespuesta> rango(@RequestParam int min, @RequestParam int max) {
        return servicio.rango(min, max).stream().map(ProductoRespuesta::de).toList();
    }

    @GetMapping("/resumen")
    public ResumenInventario resumen() {
        return servicio.resumen();
    }

    @GetMapping("/{id}")
    public ProductoRespuesta buscar(@PathVariable Long id) {
        return ProductoRespuesta.de(servicio.buscar(id));
    }

    @GetMapping("/stock-bajo")
    public List<ProductoRespuesta> stockBajo() {
        return servicio.stockBajo().stream().map(ProductoRespuesta::de).toList();
    }

    @PostMapping
    public ResponseEntity<ProductoRespuesta> crear(@Valid @RequestBody NuevoProducto datos) {
        Producto creado = servicio.crear(datos);
        return ResponseEntity
                .created(URI.create("/api/productos/" + creado.getId()))
                .body(ProductoRespuesta.de(creado));
    }

    @PostMapping("/{id}/reposiciones")
    public ProductoRespuesta reponer(@PathVariable Long id, @Valid @RequestBody Reposicion reposicion) {
        return ProductoRespuesta.de(servicio.reponer(id, reposicion.cantidad()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        servicio.eliminar(id);
    }
}
