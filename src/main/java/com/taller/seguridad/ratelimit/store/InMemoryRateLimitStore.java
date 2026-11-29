package com.taller.seguridad.ratelimit.store;

import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/** Implementación en memoria, válida mientras la aplicación tenga una sola instancia. */
@Component
public class InMemoryRateLimitStore implements RateLimitStore {

    private static final long LIMPIEZA_CADA = 1000;
    static final int MAX_CLAVES = 10_000;
    private static final String PREFIJO_DESBORDE = "sistema:desborde:";

    private final Clock clock;
    private final ConcurrentHashMap<String, Ventana> ventanas = new ConcurrentHashMap<>();
    private final AtomicLong operaciones = new AtomicLong();

    public InMemoryRateLimitStore() {
        this(Clock.systemUTC());
    }

    InMemoryRateLimitStore(Clock clock) {
        this.clock = clock;
    }

    @Override
    public synchronized Resultado incrementar(String clave, Duration ventana) {
        Instant ahora = clock.instant();
        limpiarVentanasVencidas(ahora);

        String claveEfectiva = clave;
        if (!ventanas.containsKey(clave) && ventanas.size() >= MAX_CLAVES) {
            // Desbordamiento por familia: una avalancha de usernames no bloquea el contador por IP.
            claveEfectiva = PREFIJO_DESBORDE + familia(clave);
        }

        Ventana estado = ventanas.compute(claveEfectiva, (ignorado, actual) -> {
            if (actual == null || !ahora.isBefore(actual.expiraEn())) {
                return new Ventana(ahora.plus(ventana), 1);
            }
            return new Ventana(actual.expiraEn(), actual.contador() + 1);
        });

        long reintentar = Math.max(1, Duration.between(ahora, estado.expiraEn()).getSeconds());
        return new Resultado(estado.contador(), reintentar);
    }

    private void limpiarVentanasVencidas(Instant ahora) {
        if (operaciones.incrementAndGet() % LIMPIEZA_CADA == 0 || ventanas.size() >= MAX_CLAVES) {
            ventanas.entrySet().removeIf(entrada -> !ahora.isBefore(entrada.getValue().expiraEn()));
        }
    }

    /** Familia de la clave (prefijo `tipo:subtipo`) para agrupar el desbordamiento. */
    private static String familia(String clave) {
        int primero = clave.indexOf(':');
        if (primero < 0) {
            return "otros";
        }
        int segundo = clave.indexOf(':', primero + 1);
        return segundo < 0 ? clave.substring(0, primero) : clave.substring(0, segundo);
    }

    private record Ventana(Instant expiraEn, int contador) {
    }
}
