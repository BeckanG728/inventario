package com.taller.catalogo.exception;

/** Recurso de catálogo no encontrado (categoría o proveedor). */
public class CatalogoNotFoundException extends RuntimeException {

    private CatalogoNotFoundException(String mensaje) {
        super(mensaje);
    }

    public static CatalogoNotFoundException categoria(Long id) {
        return new CatalogoNotFoundException("Categoría no encontrada con id: " + id);
    }

    public static CatalogoNotFoundException proveedor(Long id) {
        return new CatalogoNotFoundException("Proveedor no encontrado con id: " + id);
    }
}
