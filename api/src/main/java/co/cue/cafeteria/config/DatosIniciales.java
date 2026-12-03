package co.cue.cafeteria.config;

import co.cue.cafeteria.producto.Categoria;
import co.cue.cafeteria.producto.Producto;
import co.cue.cafeteria.producto.ProductoRepository;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Carga el menÃº inicial la primera vez que la API arranca con la base vacÃ­a. */
@Configuration
public class DatosIniciales {

    private static final Logger log = LoggerFactory.getLogger(DatosIniciales.class);

    @Bean
    CommandLineRunner cargarMenu(ProductoRepository productos,
                                 @Value("${cafeteria.cargar-menu:true}") boolean cargar) {
        return args -> {
            if (!cargar) {
                log.info("Carga del menÃº inicial desactivada");
                return;
            }
            if (productos.count() > 0) {
                log.info("La base ya tiene {} productos; no se cargan datos iniciales", productos.count());
                return;
            }
            productos.saveAll(List.of(
                    new Producto("Caf\u00E9 americano", Categoria.BEBIDA, 3500, 50),
                    new Producto("Capuchino", Categoria.BEBIDA, 5500, 40),
                    new Producto("Jugo de mora", Categoria.BEBIDA, 6000, 20),
                    new Producto("Pandebono", Categoria.PANADERIA, 2500, 30),
                    new Producto("Croissant", Categoria.PANADERIA, 4500, 15),
                    new Producto("Torta de zanahoria", Categoria.POSTRE, 7000, 4)));
            log.info("MenÃº inicial cargado: {} productos", productos.count());
        };
    }
}
