package com.taller.compartido;

import java.util.Locale;

/** Patrones LIKE con comodines escapados: `%` y `_` del usuario se buscan literalmente. */
public final class FiltroLike {

    public static final char ESCAPE = '\\';

    private FiltroLike() {
    }

    public static String contiene(String texto) {
        String escapado = texto
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
        return "%" + escapado.toLowerCase(Locale.ROOT) + "%";
    }

    /** Variante que conserva la caja original (p. ej. RUC). */
    public static String contieneSinNormalizar(String texto) {
        String escapado = texto
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
        return "%" + escapado + "%";
    }
}
