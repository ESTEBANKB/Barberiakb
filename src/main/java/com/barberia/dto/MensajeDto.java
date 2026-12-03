package com.barberia.dto;

import java.time.LocalDateTime;

public record MensajeDto(
        Long idMensaje,
        Long idRemitente,
        String nombreRemitente,
        String cuerpo,
        LocalDateTime fechaEnvio,
        boolean mio
) {
}
