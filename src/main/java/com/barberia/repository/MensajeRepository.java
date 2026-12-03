package com.barberia.repository;

import com.barberia.entity.Mensaje;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MensajeRepository extends JpaRepository<Mensaje, Long> {

    @Query("""
            SELECT m FROM Mensaje m
            JOIN FETCH m.remitente
            WHERE m.conversacion.idConversacion = :idConversacion
            ORDER BY m.fechaEnvio ASC
            """)
    List<Mensaje> findByConversacionIdOrdenados(@Param("idConversacion") Long idConversacion);
}
