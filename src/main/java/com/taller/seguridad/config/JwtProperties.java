package com.taller.seguridad.config;

import jakarta.annotation.PostConstruct;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

/** Parámetros JWT enlazados desde el prefijo {@code jwt}; validados al arrancar. */
@ConfigurationProperties(prefix = "jwt")
public record JwtProperties(String secret, Long expiration) {

    static final int MIN_JWT_SECRET_BYTES = 32;

    private static final String JWT_SECRET_EJEMPLO =
            "cambiar_por_una_cadena_aleatoria_de_minimo_64_caracteres";
    private static final List<String> MARCADORES_EJEMPLO =
            List.of("cambiar", "ejemplo", "example", "placeholder", "changeme", "reemplazar");

    @PostConstruct
    public void validateEnvironment() {
        if (secret == null || secret.isBlank()) {
            throw new IllegalStateException("FATAL: la variable JWT_SECRET es obligatoria y no puede estar vacía");
        }
        int secretBytes = secret.getBytes(StandardCharsets.UTF_8).length;
        if (secretBytes < MIN_JWT_SECRET_BYTES) {
            throw new IllegalStateException(
                    "FATAL: JWT_SECRET debe tener al menos " + MIN_JWT_SECRET_BYTES + " bytes para HS256");
        }
        String normalizado = secret.toLowerCase(Locale.ROOT).trim();
        if (JWT_SECRET_EJEMPLO.equals(secret)
                || MARCADORES_EJEMPLO.stream().anyMatch(marcador -> esMarcador(normalizado, marcador))) {
            throw new IllegalStateException(
                    "FATAL: JWT_SECRET es un valor de ejemplo; genere una cadena aleatoria y reemplácelo");
        }
        if (expiration == null || expiration <= 0) {
            throw new IllegalStateException("FATAL: la variable JWT_EXPIRACION_SEGUNDOS debe ser mayor que 0");
        }
    }

    /** Solo rechaza marcadores delimitados al inicio: evita falsos positivos en secretos aleatorios. */
    private static boolean esMarcador(String normalizado, String marcador) {
        return normalizado.equals(marcador)
                || normalizado.startsWith(marcador + "_")
                || normalizado.startsWith(marcador + "-");
    }
}
