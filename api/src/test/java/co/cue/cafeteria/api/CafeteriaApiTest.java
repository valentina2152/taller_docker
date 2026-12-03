package co.cue.cafeteria.api;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;

/** Pruebas de API contra el sistema levantado con Docker Compose. */
@Tag("api")
class CafeteriaApiTest {
    private static final String URL = System.getProperty("api.url", "http://localhost:8080");
    private final RestTestClient cliente = RestTestClient.bindToServer().baseUrl(URL).build();
    record Creado(long id) {}

    private long crearProducto(int stock) {
        String nombre = "Prueba " + UUID.randomUUID().toString().substring(0, 8);
        String cuerpo = """
                {"nombre": "%s", "categoria": "POSTRE", "precio": 3000, "stock": %d}
                """.formatted(nombre, stock);
        return cliente.post().uri("/api/productos").contentType(MediaType.APPLICATION_JSON).body(cuerpo)
                .exchange().expectStatus().isCreated().expectBody(Creado.class).returnResult().getResponseBody().id();
    }

    private RestTestClient.ResponseSpec vender(long productoId, int cantidad) {
        return cliente.post().uri("/api/ventas").contentType(MediaType.APPLICATION_JSON)
                .body("{\"productoId\": %d, \"cantidad\": %d}".formatted(productoId, cantidad)).exchange();
    }

    @Test
    void nginxSirveLaPaginaDelMenu() {
        cliente.get().uri("/").exchange().expectStatus().isOk().expectBody(String.class)
                .value(html -> assertThat(html).contains("Cafeter\u00EDa El Grano"));
    }

    @Test
    void elMenuInicialEstaCargado() {
        cliente.get().uri("/api/productos").exchange().expectStatus().isOk().expectBody()
                .jsonPath("$[0].nombre").isEqualTo("Caf\u00E9 americano");
    }

    @Test
    void unProductoCreadoSePuedeConsultar() {
        long id = crearProducto(10);
        cliente.get().uri("/api/productos/{id}", id).exchange().expectStatus().isOk().expectBody()
                .jsonPath("$.stock").isEqualTo(10).jsonPath("$.disponible").isEqualTo(true);
    }

    @Test
    void unaVentaDescuentaElStock() {
        long id = crearProducto(10);
        vender(id, 4).expectStatus().isCreated().expectBody().jsonPath("$.total").isEqualTo(12000)
                .jsonPath("$.stockRestante").isEqualTo(6);
        cliente.get().uri("/api/productos/{id}", id).exchange().expectBody().jsonPath("$.stock").isEqualTo(6);
    }

    @Test
    void venderMasDeLoQueHayResponde409() {
        long id = crearProducto(2);
        vender(id, 5).expectStatus().isEqualTo(409).expectBody().jsonPath("$.detail")
                .value(String.class, detalle -> assertThat(detalle).startsWith("Stock insuficiente"));
    }

    @Test
    void unProductoQueNoExisteResponde404() {
        cliente.get().uri("/api/productos/999999").exchange().expectStatus().isNotFound()
                .expectHeader().contentType(MediaType.APPLICATION_PROBLEM_JSON);
    }

    @Test
    void datosInvalidosResponden400ConElDetalleDeCadaCampo() {
        cliente.post().uri("/api/productos").contentType(MediaType.APPLICATION_JSON).body("{}").exchange()
                .expectStatus().isBadRequest().expectBody().jsonPath("$.errores.nombre")
                .isEqualTo("El nombre es obligatorio").jsonPath("$.errores.categoria")
                .isEqualTo("La categor\u00EDa es obligatoria");
    }

    @Test
    void rangoDePrecioIncluyeElCafeAmericano() {
        cliente.get().uri("/api/productos/rango?min=3500&max=3500").exchange()
                .expectStatus().isOk().expectBody()
                .jsonPath("$[0].nombre").isEqualTo("Caf\u00E9 americano");
    }

    @Test
    void resumenTieneLosProductosIniciales() {
        cliente.get().uri("/api/productos/resumen").exchange()
                .expectStatus().isOk().expectBody()
                .jsonPath("$.productos").value(Integer.class, n -> assertThat(n).isGreaterThanOrEqualTo(6));
    }

    @Test
    void reponerAumentaElStock() {
        long id = crearProducto(2);
        cliente.post().uri("/api/productos/{id}/reposiciones", id)
                .contentType(MediaType.APPLICATION_JSON)
                .body("{\"cantidad\":20}").exchange()
                .expectStatus().isOk().expectBody().jsonPath("$.stock").isEqualTo(22);
    }

    @Test
    void soloSeEliminanProductosSinVentas() {
        long conVentas = crearProducto(5);
        vender(conVentas, 1).expectStatus().isCreated();
        cliente.delete().uri("/api/productos/{id}", conVentas).exchange().expectStatus().isEqualTo(409);
        long sinVentas = crearProducto(5);
        cliente.delete().uri("/api/productos/{id}", sinVentas).exchange().expectStatus().isNoContent();
        cliente.get().uri("/api/productos/{id}", sinVentas).exchange().expectStatus().isNotFound();
    }
}
