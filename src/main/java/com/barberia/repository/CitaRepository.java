package com.barberia.repository;

import com.barberia.entity.Cita;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface CitaRepository extends JpaRepository<Cita, Long> {

    @EntityGraph(attributePaths = {"cliente", "cliente.usuario", "barbero", "servicio"})
    Optional<Cita> findById(Long id);

    @Query("""
            SELECT c FROM Cita c
            JOIN FETCH c.cliente cl
            LEFT JOIN FETCH cl.usuario
            JOIN FETCH c.barbero
            JOIN FETCH c.servicio
            WHERE c.idCita = :id
            """)
    Optional<Cita> findByIdConDetalles(@Param("id") Long id);

    @EntityGraph(attributePaths = {"cliente", "cliente.usuario", "barbero", "servicio"})
    List<Cita> findByCliente_IdClienteOrderByFechaHoraDesc(Long idCliente);

    @EntityGraph(attributePaths = {"cliente", "cliente.usuario", "barbero", "servicio"})
    List<Cita> findByBarbero_IdUsuarioOrderByFechaHoraAsc(Long idBarbero);

    @EntityGraph(attributePaths = {"cliente", "cliente.usuario", "barbero", "servicio"})
    List<Cita> findByBarbero_IdUsuarioAndFechaHoraBetweenAndEstadoInOrderByFechaHoraAsc(
            Long idBarbero, LocalDateTime inicio, LocalDateTime fin, Collection<String> estados);

    @EntityGraph(attributePaths = {"cliente", "cliente.usuario", "barbero", "servicio"})
    List<Cita> findByBarbero_IdUsuarioAndEstadoInOrderByFechaHoraAsc(
            Long idBarbero, Collection<String> estados);

    @EntityGraph(attributePaths = {"cliente", "cliente.usuario", "barbero", "servicio"})
    List<Cita> findByBarbero_IdUsuarioAndEstadoInOrderByFechaHoraDesc(
            Long idBarbero, Collection<String> estados);

    @EntityGraph(attributePaths = {"cliente", "cliente.usuario", "barbero", "servicio"})
    List<Cita> findByBarbero_IdUsuarioAndFechaHoraLessThanAndEstadoInOrderByFechaHoraAsc(
            Long idBarbero, LocalDateTime hasta, Collection<String> estados);

    @EntityGraph(attributePaths = {"cliente", "cliente.usuario", "barbero", "servicio"})
    List<Cita> findByBarbero_IdUsuarioAndFechaHoraGreaterThanEqualAndEstadoInOrderByFechaHoraAsc(
            Long idBarbero, LocalDateTime desde, Collection<String> estados);

    @EntityGraph(attributePaths = {"cliente", "cliente.usuario", "barbero", "servicio"})
    List<Cita> findByCliente_IdClienteAndFechaHoraGreaterThanEqualAndEstadoInOrderByFechaHoraAsc(
            Long idCliente, LocalDateTime desde, Collection<String> estados);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM Cita c WHERE c.idCita = :id")
    Optional<Cita> findByIdForUpdate(@Param("id") Long id);

    List<Cita> findByEstadoInAndRecordatorioEnviadoFalseAndFechaHoraBetween(
            Collection<String> estados, LocalDateTime desde, LocalDateTime hasta);

    long countByEstado(String estado);

    long countByBarbero_IdUsuarioAndFechaHoraLessThanAndEstadoIn(
            Long idBarbero, LocalDateTime hasta, Collection<String> estados);

    boolean existsByBarbero_IdUsuarioAndFechaHoraAndEstadoIn(
            Long idBarbero, LocalDateTime fechaHora, Collection<String> estados);

    boolean existsByBarbero_IdUsuarioAndFechaHoraAndEstadoInAndIdCitaNot(
            Long idBarbero, LocalDateTime fechaHora, Collection<String> estados, Long idCita);
}
