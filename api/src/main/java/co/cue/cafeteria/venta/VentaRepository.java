package co.cue.cafeteria.venta;

import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface VentaRepository extends JpaRepository<Venta, Long> {

    boolean existsByProductoId(Long productoId);

    /** @EntityGraph trae el producto en la misma consulta (JOIN) y evita el problema N+1. */
    @EntityGraph(attributePaths = "producto")
    List<Venta> findAllByOrderByIdDesc();

    @Query("""
            select new co.cue.cafeteria.venta.TotalPorProducto(
                v.producto.nombre, sum(v.cantidad), sum(v.total))
            from Venta v
            group by v.producto.nombre
            order by sum(v.total) desc
            """)
    List<TotalPorProducto> totalesPorProducto();
}
