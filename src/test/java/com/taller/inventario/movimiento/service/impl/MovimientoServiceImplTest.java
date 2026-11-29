package com.taller.inventario.movimiento.service.impl;

import com.taller.catalogo.api.ProductoStock;
import com.taller.catalogo.api.ProductoStockMinimo;
import com.taller.catalogo.producto.dto.response.ProductoResponse;
import com.taller.catalogo.unidad.service.ConversorUnidades;
import com.taller.inventario.api.HistorialMovimientos;
import com.taller.inventario.api.MovimientoDetalle;
import com.taller.inventario.movimiento.enums.TipoMovimiento;
import com.taller.inventario.movimiento.repository.MovimientoInventarioRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MovimientoServiceImplTest {

    @Mock
    private ProductoStock productoStock;
    @Mock
    private ProductoStockMinimo productoStockMinimo;
    @Mock
    private ConversorUnidades conversorUnidades;
    @Mock
    private MovimientoInventarioRepository movimientoInventarioRepository;
    @Mock
    private HistorialMovimientos historialMovimientos;

    @InjectMocks
    private MovimientoServiceImpl service;

    private void usarClockFijo() {
        org.springframework.test.util.ReflectionTestUtils.setField(
                service, "clock", Clock.fixed(Instant.parse("2026-11-29T12:00:00Z"), ZoneOffset.UTC));
    }

    private ProductoResponse producto(long id, String nombre) {
        return new ProductoResponse(id, "PRD-" + id, nombre, null, 5, 2, false,
                BigDecimal.TEN, true, 1L, "Cat", 1L, "Prov", 1L, "UND", "Unidad", null, null, 1);
    }

    private MovimientoDetalle entrada(long productoId) {
        return new MovimientoDetalle(1L, Instant.now(), TipoMovimiento.ENTRADA, 2, 2, 0, 2,
                BigDecimal.TEN, "Compra", productoId, "PRD", "Producto", null, 1L, "jefe", "UND", 1, 2);
    }

    @Test
    void productosFrecuentesEntrada_ordenaPorFrecuenciaYLimitaACinco() {
        usarClockFijo();
        when(historialMovimientos.consultarEntre(any(), any(), eq(TipoMovimiento.ENTRADA)))
                .thenReturn(List.of(entrada(1), entrada(1), entrada(2), entrada(3)));
        when(productoStockMinimo.consultarActivos()).thenReturn(List.of(
                producto(1, "A"), producto(2, "B"), producto(3, "C"),
                producto(4, "D"), producto(5, "E"), producto(6, "F")));

        List<ProductoResponse> respuesta = service.productosFrecuentesEntrada();

        assertEquals(5, respuesta.size());
        assertEquals(List.of(1L, 2L, 3L, 4L, 5L),
                respuesta.stream().map(ProductoResponse::id).toList());
    }
}
