package com.barberia.repository;

import com.barberia.entity.Conversacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ConversacionRepository extends JpaRepository<Conversacion, Long> {

    @Query("""
            SELECT c FROM Conversacion c
            JOIN FETCH c.cita ci
            JOIN FETCH ci.cliente cl
            LEFT JOIN FETCH cl.usuario
            JOIN FETCH ci.barbero
            JOIN FETCH ci.servicio
            WHERE ci.idCita = :idCita
            """)
    Optional<Conversacion> findByCitaIdConDetalles(@Param("idCita") Long idCita);

    @Query("""
            SELECT c FROM Conversacion c
            JOIN FETCH c.cita ci
            JOIN FETCH ci.cliente cl
            LEFT JOIN FETCH cl.usuario
            JOIN FETCH ci.barbero
            JOIN FETCH ci.servicio
            WHERE c.idConversacion = :id
            """)
    Optional<Conversacion> findByIdConDetalles(@Param("id") Long id);

    @Query("""
            SELECT DISTINCT c FROM Conversacion c
            JOIN FETCH c.cita ci
            JOIN FETCH ci.cliente cl
            LEFT JOIN FETCH cl.usuario
            JOIN FETCH ci.barbero
            JOIN FETCH ci.servicio
            WHERE ci.barbero.idUsuario = :userId
               OR cl.usuario.idUsuario = :userId
            """)
    List<Conversacion> findByParticipante(@Param("userId") Long userId);
}
