package co.cue.cafeteria;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import co.cue.cafeteria.producto.Producto;
import co.cue.cafeteria.producto.ProductoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/** Prueba de integraciÃ³n: la aplicaciÃ³n completa, con H2 en lugar de PostgreSQL. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class CafeteriaApplicationTests {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ProductoRepository productos;

    private Long idDe(String nombre) {
        return productos.findAll().stream()
                .filter(p -> p.getNombre().equals(nombre))
                .map(Producto::getId)
                .findFirst().orElseThrow();
    }

    @Test
    void alArrancarSeCargaElMenuInicial() {
        assertThat(productos.count()).isEqualTo(6);
    }

    @Test
    void unaVentaDescuentaElStockEnLaBaseDeDatos() throws Exception {
        Long id = idDe("Capuchino");

        mvc.perform(post("/api/ventas").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productoId\": %d, \"cantidad\": 3}".formatted(id)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.total").value(16500))
                .andExpect(jsonPath("$.stockRestante").value(37));

        mvc.perform(get("/api/productos/{id}", id))
                .andExpect(jsonPath("$.stock").value(37));
    }

    @Test
    void noSePuedeEliminarUnProductoQueTieneVentas() throws Exception {
        Long id = idDe("Pandebono");
        mvc.perform(post("/api/ventas").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productoId\": %d, \"cantidad\": 1}".formatted(id)))
                .andExpect(status().isCreated());

        mvc.perform(delete("/api/productos/{id}", id))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("No se puede eliminar Pandebono: tiene ventas registradas"));
    }
}
