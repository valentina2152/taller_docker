package co.cue.cafeteria.producto;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import co.cue.cafeteria.comun.NoEncontradoException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

/** Prueba de la capa web: solo se carga ProductoController y el manejador de errores. */
@WebMvcTest(ProductoController.class)
class ProductoControllerTest {
    @Autowired private MockMvc mvc;
    @MockitoBean private ProductoService servicio;

    private static Producto conId(Producto producto, long id) {
        ReflectionTestUtils.setField(producto, "id", id);
        return producto;
    }

    @Test
    void buscarDevuelveElProductoEnJson() throws Exception {
        when(servicio.buscar(2L)).thenReturn(conId(new Producto("Capuchino", Categoria.BEBIDA, 5500, 40), 2));
        mvc.perform(get("/api/productos/2")).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.nombre").value("Capuchino"))
                .andExpect(jsonPath("$.categoria").value("BEBIDA"))
                .andExpect(jsonPath("$.disponible").value(true));
    }

    @Test
    void unProductoQueNoExisteResponde404ConProblemDetail() throws Exception {
        when(servicio.buscar(99L)).thenThrow(new NoEncontradoException("No existe el producto 99"));
        mvc.perform(get("/api/productos/99")).andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("No existe el producto 99"));
    }

    @Test
    void crearConDatosInvalidosResponde400YNoLlamaAlServicio() throws Exception {
        String cuerpo = """
                {"nombre": "", "categoria": "BEBIDA", "precio": 0}
                """;
        mvc.perform(post("/api/productos").contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.nombre").value("El nombre es obligatorio"))
                .andExpect(jsonPath("$.errores.precio").value("El precio debe ser mayor que cero"))
                .andExpect(jsonPath("$.errores.stock").value("El stock es obligatorio"));
        verifyNoInteractions(servicio);
    }

    @Test
    void crearResponde201ConLaUbicacionDelProductoNuevo() throws Exception {
        when(servicio.crear(any())).thenReturn(conId(new Producto("Tinto", Categoria.BEBIDA, 2000, 30), 7));
        String cuerpo = """
                {"nombre": "Tinto", "categoria": "BEBIDA", "precio": 2000, "stock": 30}
                """;
        mvc.perform(post("/api/productos").contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isCreated()).andExpect(header().string("Location", "/api/productos/7"))
                .andExpect(jsonPath("$.nombre").value("Tinto"));
    }

    @Test
    void unaCategoriaQueNoExisteResponde400() throws Exception {
        mvc.perform(get("/api/productos").param("categoria", "LICORES"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void reponerResponde200ConElStockNuevo() throws Exception {
        when(servicio.reponer(5L, 20))
                .thenReturn(conId(new Producto("Croissant", Categoria.PANADERIA, 4500, 35), 5));
        mvc.perform(post("/api/productos/5/reposiciones").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"cantidad\":20}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stock").value(35));
    }

    @Test
    void reponerSinCantidadResponde400() throws Exception {
        mvc.perform(post("/api/productos/5/reposiciones").contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.cantidad").value("La cantidad es obligatoria"));
        verifyNoInteractions(servicio);
    }

    @Test
    void rangoSinMaximoResponde400() throws Exception {
        mvc.perform(get("/api/productos/rango").param("min", "3000"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void resumenResponde200() throws Exception {
        when(servicio.resumen()).thenReturn(new ResumenInventario(2, 10, 35000, 0));
        mvc.perform(get("/api/productos/resumen"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productos").value(2))
                .andExpect(jsonPath("$.valorInventario").value(35000));
    }
}
