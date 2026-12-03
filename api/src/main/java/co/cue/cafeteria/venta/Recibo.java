package co.cue.cafeteria.venta;

/** Lo que responde la API después de una venta. */
public record Recibo(Long ventaId, String producto, int cantidad, int total, int stockRestante) {
}
