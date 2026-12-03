package co.cue.cafeteria.venta;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ventas")
public class VentaController {

    private final VentaService servicio;

    public VentaController(VentaService servicio) {
        this.servicio = servicio;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Recibo vender(@Valid @RequestBody NuevaVenta pedido) {
        return servicio.vender(pedido);
    }

    @GetMapping
    public List<VentaRespuesta> listar() {
        return servicio.listar();
    }

    @GetMapping("/totales")
    public List<TotalPorProducto> totales() {
        return servicio.totalesPorProducto();
    }
}
