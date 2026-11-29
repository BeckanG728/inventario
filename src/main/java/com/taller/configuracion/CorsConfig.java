package com.taller.configuracion;

import com.taller.configuracion.propiedades.CorsProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;
import java.util.Set;

@Configuration
@RequiredArgsConstructor
public class CorsConfig {

    static final Set<String> ORIGENES_PERMITIDOS =
            Set.of("http://localhost:4200", "https://www.tallermecanico.pe");

    private final CorsProperties properties;

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        List<String> configurados = properties.origenes() == null
                ? List.of()
                : properties.origenes().stream()
                .map(String::trim)
                .filter(origen -> !origen.isEmpty())
                .toList();
        if (configurados.size() != ORIGENES_PERMITIDOS.size()
            || !ORIGENES_PERMITIDOS.containsAll(configurados)) {
            throw new IllegalStateException(
                    "FATAL: CORS_ORIGENES debe contener exactamente " + ORIGENES_PERMITIDOS);
        }

        CorsConfiguration configuracion = new CorsConfiguration();
        configuracion.setAllowedOrigins(configurados);
        configuracion.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuracion.setAllowedHeaders(List.of(
                "Authorization", "Content-Type", "Accept", "X-Requested-With", "Idempotency-Key"));
        configuracion.setExposedHeaders(List.of("Content-Disposition", "Retry-After"));
        configuracion.setAllowCredentials(false);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuracion);
        return source;
    }
}
