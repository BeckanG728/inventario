package com.taller.catalogo.producto.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.math.BigDecimal;

public record ProductoResponse(
        Long id,
        String codigo,
        String nombre,
        String descripcion,
        Integer stockActual,
        Integer stockMinimo,
        boolean stockCritico,
        @JsonInclude(JsonInclude.Include.NON_NULL)
        BigDecimal costoUltimaCompra,
        boolean activo,
        Long categoriaId,
        String categoriaNombre,
        Long proveedorId,
        String proveedorRazonSocial,
        Long unidadBaseId,
        String unidadBaseCodigo,
        String unidadBaseNombre,
        Long unidadPresentacionId,
        String unidadPresentacionCodigo,
        Integer factorPresentacion
) {

    /** Copia sin datos de compra: la clave se omite del JSON por NON_NULL. */
    public ProductoResponse sinCosto() {
        return new ProductoResponse(id, codigo, nombre, descripcion, stockActual, stockMinimo,
                stockCritico, null, activo, categoriaId, categoriaNombre, proveedorId,
                proveedorRazonSocial, unidadBaseId, unidadBaseCodigo, unidadBaseNombre,
                unidadPresentacionId, unidadPresentacionCodigo, factorPresentacion);
    }
}
