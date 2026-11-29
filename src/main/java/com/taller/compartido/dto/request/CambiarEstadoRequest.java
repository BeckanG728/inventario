package com.taller.compartido.dto.request;

import jakarta.validation.constraints.NotNull;

/** Body único para activar o desactivar una entidad del catálogo. */
public record CambiarEstadoRequest(
        @NotNull(message = "El estado activo es obligatorio")
        Boolean activo
) {
}
