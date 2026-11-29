package com.taller.inventario.movimiento.service;

import com.taller.catalogo.producto.dto.response.ProductoResponse;
import com.taller.inventario.movimiento.dto.request.AjusteRequest;
import com.taller.inventario.movimiento.dto.request.EntradaRequest;
import com.taller.inventario.movimiento.dto.response.EntradaResponse;
import com.taller.inventario.movimiento.dto.response.MovimientoResponse;

import java.util.List;

public interface MovimientoService {

    MovimientoResponse ajuste(AjusteRequest request, Long usuarioId);

    EntradaResponse entrada(EntradaRequest request, Long usuarioId);

    /** Cinco productos activos con más entradas en los últimos 90 días. */
    List<ProductoResponse> productosFrecuentesEntrada();
}
