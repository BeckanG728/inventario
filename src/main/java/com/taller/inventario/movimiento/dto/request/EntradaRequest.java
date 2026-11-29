package com.taller.inventario.movimiento.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record EntradaRequest(
        @NotNull(message = "El producto es obligatorio")
        Long productoId,

        @NotNull(message = "El proveedor es obligatorio")
        Long proveedorId,

        @Positive(message = "Cantidad debe ser mayor que cero")
        @Max(value = 1_000_000, message = "La cantidad admite hasta 1,000,000 unidades")
        Integer cantidad,

        @NotNull(message = "El costo unitario es obligatorio")
        @PositiveOrZero(message = "Costo unitario no puede ser negativo")
        @Digits(integer = 10, fraction = 2, message = "Costo unitario admite hasta 10 enteros y 2 decimales")
        BigDecimal costoUnitario,

        String unidadRegistro,

        @Positive(message = "El factor debe ser mayor que cero")
        Integer factorAplicado,

        @Positive(message = "La cantidad exacta debe ser mayor que cero")
        @DecimalMax(value = "1000000", message = "La cantidad exacta admite hasta 1,000,000")
        @Digits(integer = 10, fraction = 4, message = "La cantidad exacta admite hasta 4 decimales")
        BigDecimal cantidadExacta
) {
}
