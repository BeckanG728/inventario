package com.taller.monitoreo.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.taller.catalogo.producto.dto.response.ProductoResponse;
import com.taller.compartido.EstadoStock;
import java.math.BigDecimal;

/** Vista operativa de existencias: datos del producto más clasificación y sugerencia de reposición. */
public record ExistenciaConsultaResponse(
        Long id,
        String codigo,
        String nombre,
        String descripcion,
        String unidadBaseCodigo,
        String unidadBaseNombre,
        String unidadPresentacionCodigo,
        Integer factorPresentacion,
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
        EstadoStock estadoStock,
        Integer cantidadSugerida
) {

    public static ExistenciaConsultaResponse desde(ProductoResponse base, EstadoStock estadoStock,
                                                   Integer cantidadSugerida) {
        return new ExistenciaConsultaResponse(
                base.id(), base.codigo(), base.nombre(), base.descripcion(),
                base.unidadBaseCodigo(), base.unidadBaseNombre(), base.unidadPresentacionCodigo(),
                base.factorPresentacion(),
                base.stockActual(), base.stockMinimo(), base.stockCritico(),
                base.costoUltimaCompra(), base.activo(), base.categoriaId(), base.categoriaNombre(),
                base.proveedorId(), base.proveedorRazonSocial(), estadoStock, cantidadSugerida);
    }

    /** Copia sin datos de compra para MECÁNICO; la clave se omite del JSON por NON_NULL. */
    public ExistenciaConsultaResponse sinCosto() {
        return new ExistenciaConsultaResponse(id, codigo, nombre, descripcion,
                unidadBaseCodigo, unidadBaseNombre, unidadPresentacionCodigo, factorPresentacion,
                stockActual, stockMinimo, stockCritico, null, activo, categoriaId, categoriaNombre,
                proveedorId, proveedorRazonSocial, estadoStock, cantidadSugerida);
    }
}
