package com.taller.seguridad.api;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

/** Utilidad para decisiones de presentación que dependen del rol autenticado. */
public final class RolesSeguridad {

    public static final String ROL_MECANICO = "ROLE_MECANICO";

    private RolesSeguridad() {
    }

    /** MECÁNICO no debe recibir datos de costes de compra en ninguna respuesta. */
    public static boolean esMecanico() {
        Authentication autenticacion = SecurityContextHolder.getContext().getAuthentication();
        if (autenticacion == null) {
            return false;
        }
        return autenticacion.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(ROL_MECANICO::equals);
    }
}
