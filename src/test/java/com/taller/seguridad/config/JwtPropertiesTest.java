package com.taller.seguridad.config;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtPropertiesTest {

    private static final String VALID_SECRET = "a".repeat(32);

    private JwtProperties buildConfig(String secret, Long expiration) {
        return new JwtProperties(secret, expiration);
    }

    @Test
    void validateEnvironment_withAllValues_doesNotThrow() {
        JwtProperties config = buildConfig(VALID_SECRET, 3600L);
        assertDoesNotThrow(config::validateEnvironment);
    }

    @Test
    void validateEnvironment_nullSecret_throws() {
        JwtProperties config = buildConfig(null, 3600L);
        assertThrows(IllegalStateException.class, config::validateEnvironment);
    }

    @Test
    void validateEnvironment_blankSecret_throws() {
        JwtProperties config = buildConfig("  ", 3600L);
        assertThrows(IllegalStateException.class, config::validateEnvironment);
    }

    @Test
    void validateEnvironment_shortSecret_throws() {
        JwtProperties config = buildConfig("secret", 3600L);
        assertThrows(IllegalStateException.class, config::validateEnvironment);
    }

    @Test
    void validateEnvironment_zeroExpiration_throws() {
        JwtProperties config = buildConfig(VALID_SECRET, 0L);
        assertThrows(IllegalStateException.class, config::validateEnvironment);
    }

    @Test
    void validateEnvironment_secretWithDelimitedMarkerInside_doesNotThrow() {
        JwtProperties config = buildConfig("a".repeat(20) + "example" + "b".repeat(20), 3600L);
        assertDoesNotThrow(config::validateEnvironment);
    }

    @Test
    void validateEnvironment_exampleSecret_throws() {
        JwtProperties config = buildConfig(
                "cambiar_por_una_cadena_aleatoria_de_minimo_64_caracteres", 3600L);
        IllegalStateException ex = assertThrows(IllegalStateException.class, config::validateEnvironment);
        assertTrue(ex.getMessage().contains("valor de ejemplo"));
    }
}
