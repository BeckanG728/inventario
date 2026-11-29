package com.taller.seguridad.ratelimit.filter;

import jakarta.servlet.http.HttpServletRequest;

public final class RateLimitPaths {

    static final String LOGIN = "/api/auth/login";

    private RateLimitPaths() {
    }

    static boolean esExcluido(String uri) {
        String normalizada = normalizar(uri);
        return "/actuator/health".equals(normalizada) || "/error".equals(normalizada);
    }

    /** Elimina parámetros de matriz y el slash final para que el gate cubra rutas equivalentes. */
    public static String normalizar(String uri) {
        if (uri == null) {
            return "";
        }
        int fin = uri.indexOf(';');
        String normalizada = fin >= 0 ? uri.substring(0, fin) : uri;
        if (normalizada.length() > 1 && normalizada.endsWith("/")) {
            normalizada = normalizada.substring(0, normalizada.length() - 1);
        }
        return normalizada;
    }

    static String ip(HttpServletRequest request) {
        return request.getRemoteAddr();
    }
}
