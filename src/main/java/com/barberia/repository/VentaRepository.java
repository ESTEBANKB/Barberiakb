package com.barberia.repository;

import com.barberia.entity.Venta;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface VentaRepository extends JpaRepository<Venta, Long> {

    @EntityGraph(attributePaths = {"usuario", "cliente", "detalles", "detalles.producto"})
    List<Venta> findAllByOrderByFechaVentaDesc();

    @EntityGraph(attributePaths = {"usuario", "cliente", "detalles", "detalles.producto"})
    List<Venta> findByFechaVentaBetweenOrderByFechaVentaDesc(LocalDateTime inicio, LocalDateTime fin);
}
