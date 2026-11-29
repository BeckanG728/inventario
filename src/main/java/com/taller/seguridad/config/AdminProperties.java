package com.taller.seguridad.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** Credenciales del ADMIN semilla, enlazadas desde el prefijo {@code admin}. */
@ConfigurationProperties(prefix = "admin")
public record AdminProperties(String username, String password) {
}
