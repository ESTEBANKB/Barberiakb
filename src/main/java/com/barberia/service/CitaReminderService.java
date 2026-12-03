package com.barberia.service;

import com.barberia.entity.Cita;
import com.barberia.repository.CitaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CitaReminderService {

    private static final Logger log = LoggerFactory.getLogger(CitaReminderService.class);

    @Autowired
    private CitaRepository citaRepository;

    @Scheduled(fixedDelay = 300000)
    @Transactional
    public void enviarRecordatorios() {
        LocalDateTime ahora = LocalDateTime.now();
        LocalDateTime limite = ahora.plusDays(1);

        List<String> estadosActivos = List.of(CitaService.ESTADO_PENDIENTE, CitaService.ESTADO_CONFIRMADA);
        List<Cita> citas = citaRepository.findByEstadoInAndRecordatorioEnviadoFalseAndFechaHoraBetween(
                estadosActivos,
                ahora,
                limite
        );

        for (Cita cita : citas) {
            Cita citaBloqueada = citaRepository.findByIdForUpdate(cita.getIdCita()).orElse(null);
            if (citaBloqueada == null) {
                continue;
            }

            String estado = citaBloqueada.getEstado();
            if (citaBloqueada.isRecordatorioEnviado() || !estadosActivos.contains(estado)) {
                continue;
            }

            log.info("Recordatorio programado para la cita {} del barbero {}.",
                    citaBloqueada.getIdCita(), citaBloqueada.getBarbero() != null ? citaBloqueada.getBarbero().getIdUsuario() : null);

            citaBloqueada.setRecordatorioEnviado(true);
            citaRepository.save(citaBloqueada);
        }
    }
}
