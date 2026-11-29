package com.taller.configuracion;

import com.taller.configuracion.propiedades.CorsProperties;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CorsConfigTest {

    private CorsConfig config(List<String> origenes) {
        return new CorsConfig(new CorsProperties(origenes));
    }

    @Test
    void soloLosDosOrigenesEstanPermitidos() {
        CorsConfigurationSource source = config(List.of(
                "http://localhost:4200", "https://www.tallermecanico.pe"))
                .corsConfigurationSource();

        CorsConfiguration cors = source.getCorsConfiguration(new MockHttpServletRequest());
        assertEquals(List.of("http://localhost:4200", "https://www.tallermecanico.pe"),
                cors.getAllowedOrigins());
        assertFalse(cors.getAllowCredentials());
        assertTrue(cors.getAllowedHeaders().contains("Idempotency-Key"));
    }

    @Test
    void comodin_oOrigenExtra_seRechazanEnArranque() {
        assertThrows(IllegalStateException.class,
                () -> config(List.of("*")).corsConfigurationSource());
        assertThrows(IllegalStateException.class,
                () -> config(List.of("http://localhost:4200", "https://www.tallermecanico.pe",
                        "https://otro.example")).corsConfigurationSource());
    }
}
