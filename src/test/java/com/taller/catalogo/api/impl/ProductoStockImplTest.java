package com.taller.catalogo.api.impl;

import com.taller.catalogo.proveedor.repository.ProveedorRepository;
import com.taller.catalogo.producto.dto.response.ProductoResponse;
import com.taller.catalogo.producto.entity.Producto;
import com.taller.catalogo.producto.mapper.ProductoMapper;
import com.taller.catalogo.producto.repository.ProductoRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductoStockImplTest {

    @Mock
    private ProductoRepository productoRepository;
    @Mock
    private ProveedorRepository proveedorRepository;
    @Mock
    private ProductoMapper productoMapper;

    @InjectMocks
    private ProductoStockImpl service;

    @Test
    void bloquearParaDescuento_bloqueaEnOrdenAscendenteYDescartaDuplicados() {
        Producto primero = mock(Producto.class);
        Producto segundo = mock(Producto.class);
        when(productoRepository.findByIdAndActivoTrueForUpdate(1L)).thenReturn(Optional.of(primero));
        when(productoRepository.findByIdAndActivoTrueForUpdate(2L)).thenReturn(Optional.of(segundo));
        when(productoMapper.toResponse(primero)).thenReturn(mock(ProductoResponse.class));
        when(productoMapper.toResponse(segundo)).thenReturn(mock(ProductoResponse.class));

        List<ProductoResponse> respuesta = service.bloquearParaDescuento(List.of(2L, 1L, 2L));

        assertEquals(2, respuesta.size());
        InOrder orden = inOrder(productoRepository);
        orden.verify(productoRepository).findByIdAndActivoTrueForUpdate(1L);
        orden.verify(productoRepository).findByIdAndActivoTrueForUpdate(2L);
    }

    @Test
    void bloquearParaDescuento_omitecProductosInactivosOInexistentes() {
        when(productoRepository.findByIdAndActivoTrueForUpdate(1L)).thenReturn(Optional.empty());

        assertEquals(0, service.bloquearParaDescuento(List.of(1L)).size());
    }
}
