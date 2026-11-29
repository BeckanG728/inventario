package com.taller.configuracion.propiedades;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

/**
 * Orígenes CORS permitidos, enlazados desde {@code cors.origenes} (lista separada por comas).
 */
@ConfigurationProperties(prefix = "cors")
public record CorsProperties(List<String> origenes) {
}
