package com.taller.catalogo.producto.service.impl;

import com.taller.catalogo.categoria.repository.CategoriaRepository;
import com.taller.catalogo.proveedor.repository.ProveedorRepository;
import com.taller.catalogo.producto.dto.request.ProductoFiltro;
import com.taller.catalogo.producto.dto.response.ProductoResponse;
import com.taller.catalogo.producto.entity.Producto;
import com.taller.catalogo.producto.mapper.ProductoMapper;
import com.taller.catalogo.producto.repository.ProductoRepository;
import com.taller.catalogo.unidad.repository.UnidadRepository;
import com.taller.inventario.api.HistorialMovimientos;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductoCostosPorRolTest {

    @Mock
    private ProductoRepository productoRepository;
    @Mock
    private CategoriaRepository categoriaRepository;
    @Mock
    private ProveedorRepository proveedorRepository;
    @Mock
    private HistorialMovimientos historialMovimientos;
    @Mock
    private ProductoMapper productoMapper;
    @Mock
    private UnidadRepository unidadRepository;

    @InjectMocks
    private ProductoServiceImpl service;

    @AfterEach
    void limpiar() {
        SecurityContextHolder.clearContext();
    }

    private void stubLista() {
        when(productoRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(org.mockito.Mockito.mock(Producto.class))));
        when(productoMapper.toResponse(any(Producto.class))).thenReturn(new ProductoResponse(
                1L, "PRD-1", "Producto", null, 5, 2, false, BigDecimal.TEN, true,
                1L, "Cat", 1L, "Prov", 1L, "UND", "Unidad", null, null, 1));
    }

    @Test
    void mecanicoNoRecibeCostoDeCompra() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("mec", null,
                        List.of(new SimpleGrantedAuthority("ROLE_MECANICO"))));
        stubLista();

        var respuesta = service.listar(0, 10, new ProductoFiltro(null, null, null, null, null, null, null));

        assertNull(respuesta.getContent().get(0).costoUltimaCompra());
    }

    @Test
    void jefeSiRecibeCostoDeCompra() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("jefe", null,
                        List.of(new SimpleGrantedAuthority("ROLE_JEFE_TALLER"))));
        stubLista();

        var respuesta = service.listar(0, 10, new ProductoFiltro(null, null, null, null, null, null, null));

        assertEquals(BigDecimal.TEN, respuesta.getContent().get(0).costoUltimaCompra());
    }
}
