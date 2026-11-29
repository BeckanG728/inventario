package com.taller.catalogo.proveedor.specification;

import com.taller.catalogo.proveedor.entity.Proveedor;
import com.taller.compartido.FiltroLike;
import org.springframework.data.jpa.domain.Specification;

public final class ProveedorSpecification {

    private ProveedorSpecification() {
    }

    public static Specification<Proveedor> razonSocialContiene(String razonSocial) {
        String patron = FiltroLike.contiene(razonSocial);
        return (root, query, cb) -> cb.like(cb.lower(root.get("razonSocial")), patron, FiltroLike.ESCAPE);
    }

    public static Specification<Proveedor> rucContiene(String ruc) {
        String patron = FiltroLike.contieneSinNormalizar(ruc);
        return (root, query, cb) -> cb.like(root.get("ruc"), patron, FiltroLike.ESCAPE);
    }

    public static Specification<Proveedor> activoIgual(boolean activo) {
        return (root, query, cb) -> cb.equal(root.get("activo"), activo);
    }
}