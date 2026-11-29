package com.taller.inventario.movimiento.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record AjusteRequest(
        @NotNull
        Long productoId,

        @PositiveOrZero
        @Max(value = 1_000_000, message = "La cantidad admite hasta 1,000,000 unidades")
        Integer cantidadFisica,

        @NotBlank
        @Size(max = 255)
        String justificacion,

        String unidadRegistro,

        @Positive(message = "El factor debe ser mayor que cero")
        Integer factorAplicado,

        @PositiveOrZero
        @DecimalMax(value = "1000000", message = "La cantidad exacta admite hasta 1,000,000")
        @Digits(integer = 10, fraction = 4, message = "La cantidad exacta admite hasta 4 decimales")
        BigDecimal cantidadFisicaExacta
) {
}
