package co.cue.cafeteria.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * ConfiguraciÃ³n del negocio, leÃ­da de las propiedades que empiezan por "cafeteria.".
 * cafeteria.stock-minimo=5  (o la variable de entorno CAFETERIA_STOCK_MINIMO=5)
 */
@ConfigurationProperties(prefix = "cafeteria")
public record CafeteriaProperties(@DefaultValue("5") int stockMinimo) {
}
