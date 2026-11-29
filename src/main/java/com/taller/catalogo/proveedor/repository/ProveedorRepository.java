package com.taller.catalogo.proveedor.repository;

import com.taller.catalogo.proveedor.entity.Proveedor;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ProveedorRepository extends JpaRepository<Proveedor, Long>,
        JpaSpecificationExecutor<Proveedor> {

    boolean existsByRuc(String ruc);

    Optional<Proveedor> findByIdAndActivoTrue(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Proveedor p where p.id = :id")
    Optional<Proveedor> findByIdForUpdate(@Param("id") Long id);
}