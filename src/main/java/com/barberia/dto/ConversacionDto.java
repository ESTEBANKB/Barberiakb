package com.barberia.dto;

import java.time.LocalDateTime;

public record ConversacionDto(
        Long idConversacion,
        Long idCita,
        LocalDateTime fechaCita,
        String estadoCita,
        String nombreServicio,
        String nombreOtroParticipante,
        LocalDateTime fechaCreacion
) {
}
