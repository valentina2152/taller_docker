package co.cue.cafeteria.venta;

import java.time.Instant;

/** Una venta tal como la muestra GET /api/ventas. */
public record VentaRespuesta(Long id, String producto, int cantidad, int total, Instant fecha) {

    public static VentaRespuesta de(Venta v) {
        return new VentaRespuesta(v.getId(), v.getProducto().getNombre(), v.getCantidad(), v.getTotal(),
                v.getFecha());
    }
}
