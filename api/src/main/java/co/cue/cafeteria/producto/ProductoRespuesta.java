package co.cue.cafeteria.producto;

/** Lo que la API devuelve de un producto. Es un DTO: no expone la entidad directamente. */
public record ProductoRespuesta(Long id, String nombre, Categoria categoria, int precio, int stock,
                                boolean disponible) {

    public static ProductoRespuesta de(Producto p) {
        return new ProductoRespuesta(p.getId(), p.getNombre(), p.getCategoria(), p.getPrecio(), p.getStock(),
                p.isDisponible());
    }
}
