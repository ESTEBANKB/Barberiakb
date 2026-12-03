package com.barberia.service;

import com.barberia.dto.DiaCitas;
import com.barberia.entity.Cita;
import com.barberia.entity.Cliente;
import com.barberia.entity.Servicio;
import com.barberia.entity.Usuario;
import com.barberia.repository.CitaRepository;
import com.barberia.repository.ServicioRepository;
import com.barberia.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Service
@Transactional
public class CitaService {

    public static final String ESTADO_PENDIENTE = "pendiente";
    public static final String ESTADO_CONFIRMADA = "confirmada";
    public static final String ESTADO_ATENDIDA = "atendida";
    public static final String ESTADO_CANCELADA = "cancelada";
    public static final String ESTADO_NO_ASISTIO = "no_asistio";

    private static final List<String> ESTADOS_ACTIVOS = List.of(ESTADO_PENDIENTE, ESTADO_CONFIRMADA);
    private static final List<String> ESTADOS_HISTORIAL = List.of(ESTADO_ATENDIDA, ESTADO_CANCELADA, ESTADO_NO_ASISTIO);
    private static final Set<String> ESTADOS_BARBERO = Set.of(
            ESTADO_CONFIRMADA, ESTADO_ATENDIDA, ESTADO_CANCELADA, ESTADO_NO_ASISTIO);

    @Autowired
    private CitaRepository citaRepository;

    @Autowired
    private ServicioRepository servicioRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ClienteService clienteService;

    public List<Cita> obtenerTodas() {
        return citaRepository.findAll();
    }

    public Optional<Cita> obtenerPorId(Long id) {
        return citaRepository.findById(id);
    }

    public List<Cita> listarPorCliente(Long idCliente) {
        return citaRepository.findByCliente_IdClienteOrderByFechaHoraDesc(idCliente);
    }

    public List<Cita> listarPorBarbero(Long idBarbero) {
        return citaRepository.findByBarbero_IdUsuarioOrderByFechaHoraAsc(idBarbero);
    }

    public List<Cita> listarActivasPorBarbero(Long idBarbero) {
        // Todas las pendientes/confirmadas (pasadas y futuras) para que el barbero las vea por día
        return citaRepository.findByBarbero_IdUsuarioAndEstadoInOrderByFechaHoraAsc(
                idBarbero, ESTADOS_ACTIVOS);
    }

    public List<Cita> listarProximasActivasPorBarbero(Long idBarbero) {
        return citaRepository.findByBarbero_IdUsuarioAndFechaHoraGreaterThanEqualAndEstadoInOrderByFechaHoraAsc(
                idBarbero, LocalDateTime.now(), ESTADOS_ACTIVOS);
    }

    public List<Cita> listarPorCerrarPorBarbero(Long idBarbero) {
        return citaRepository.findByBarbero_IdUsuarioAndFechaHoraLessThanAndEstadoInOrderByFechaHoraAsc(
                idBarbero, LocalDateTime.now(), ESTADOS_ACTIVOS);
    }

    public List<Cita> listarHistorialPorBarbero(Long idBarbero) {
        return citaRepository.findByBarbero_IdUsuarioAndEstadoInOrderByFechaHoraDesc(
                idBarbero, ESTADOS_HISTORIAL);
    }

    public long contarPorCerrarPorBarbero(Long idBarbero) {
        return citaRepository.countByBarbero_IdUsuarioAndFechaHoraLessThanAndEstadoIn(
                idBarbero, LocalDateTime.now(), ESTADOS_ACTIVOS);
    }

    public List<Cita> listarHoyPorBarbero(Long idBarbero) {
        LocalDateTime ahora = LocalDateTime.now();
        LocalDateTime fin = LocalDate.now().atTime(LocalTime.MAX);
        return citaRepository.findByBarbero_IdUsuarioAndFechaHoraBetweenAndEstadoInOrderByFechaHoraAsc(
                idBarbero, ahora, fin, ESTADOS_ACTIVOS);
    }

    public List<Cita> listarProximasPorCliente(Long idCliente) {
        return citaRepository.findByCliente_IdClienteAndFechaHoraGreaterThanEqualAndEstadoInOrderByFechaHoraAsc(
                idCliente, LocalDateTime.now(), ESTADOS_ACTIVOS);
    }

    public Map<LocalDate, List<Cita>> agruparPorDia(List<Cita> citas) {
        Map<LocalDate, List<Cita>> porDia = new LinkedHashMap<>();
        if (citas == null) {
            return porDia;
        }
        for (Cita cita : citas) {
            if (cita.getFechaHora() == null) {
                continue;
            }
            LocalDate dia = cita.getFechaHora().toLocalDate();
            porDia.computeIfAbsent(dia, key -> new ArrayList<>()).add(cita);
        }
        return porDia;
    }

    public List<Cita> filtrarPorDia(List<Cita> citas, LocalDate fecha) {
        if (citas == null || fecha == null) {
            return citas == null ? List.of() : citas;
        }
        return citas.stream()
                .filter(cita -> cita.getFechaHora() != null
                        && fecha.equals(cita.getFechaHora().toLocalDate()))
                .toList();
    }

    public List<DiaCitas> construirAgendaPorDia(List<Cita> citas) {
        Map<LocalDate, List<Cita>> porDia = agruparPorDia(citas);
        DateTimeFormatter tituloDia = DateTimeFormatter.ofPattern(
                "EEEE d 'de' MMMM yyyy", Locale.forLanguageTag("es-ES"));
        LocalDate hoy = LocalDate.now();
        List<DiaCitas> agenda = new ArrayList<>();

        porDia.forEach((dia, lista) -> {
            String titulo = tituloDia.format(dia);
            titulo = Character.toUpperCase(titulo.charAt(0)) + titulo.substring(1);
            if (dia.equals(hoy)) {
                titulo = "Hoy · " + titulo;
            } else if (dia.equals(hoy.plusDays(1))) {
                titulo = "Mañana · " + titulo;
            }
            agenda.add(new DiaCitas(dia, titulo, lista));
        });
        return agenda;
    }

    public long contarPorEstado(String estado) {
        return citaRepository.countByEstado(estado);
    }

    public Cita guardar(Cita cita) {
        return citaRepository.save(cita);
    }

    public Cita agendar(Usuario usuarioLogueado, Long idServicio, Long idBarbero, LocalDateTime fechaHora, String notas) {
        if (fechaHora == null || !fechaHora.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("La fecha y hora deben ser futuras");
        }

        Servicio servicio = servicioRepository.findById(idServicio)
                .orElseThrow(() -> new IllegalArgumentException("El servicio no existe"));
        if (!Boolean.TRUE.equals(servicio.getActivo())) {
            throw new IllegalArgumentException("El servicio no está disponible");
        }

        Usuario barbero = usuarioRepository.findById(idBarbero)
                .orElseThrow(() -> new IllegalArgumentException("El barbero no existe"));
        if (barbero.getRol() == null || !"BARBERO".equalsIgnoreCase(barbero.getRol().getCodigo())) {
            throw new IllegalArgumentException("El usuario seleccionado no es un barbero");
        }
        if (!Boolean.TRUE.equals(barbero.getActivo())) {
            throw new IllegalArgumentException("El barbero no está activo");
        }

        boolean horarioOcupado = citaRepository.existsByBarbero_IdUsuarioAndFechaHoraAndEstadoIn(
                idBarbero, fechaHora, ESTADOS_ACTIVOS);
        if (horarioOcupado) {
            throw new IllegalArgumentException("Ese horario ya está ocupado para el barbero seleccionado");
        }

        Cliente cliente = clienteService.obtenerOCrearDesdeUsuario(usuarioLogueado);

        Cita cita = new Cita();
        cita.setCliente(cliente);
        cita.setBarbero(barbero);
        cita.setServicio(servicio);
        cita.setFechaHora(fechaHora);
        cita.setEstado(ESTADO_PENDIENTE);
        cita.setMotivoEstado(null);
        cita.setRecordatorioEnviado(false);
        cita.setNotas(notas);
        return citaRepository.save(cita);
    }

    public void cancelarPorCliente(Long idCita, Long idCliente) {
        Cita cita = citaRepository.findById(idCita)
                .orElseThrow(() -> new IllegalArgumentException("La cita no existe"));

        if (cita.getCliente() == null || !idCliente.equals(cita.getCliente().getIdCliente())) {
            throw new IllegalArgumentException("No puedes cancelar una cita que no es tuya");
        }

        String estadoActual = cita.getEstado();
        if (!ESTADO_PENDIENTE.equals(estadoActual) && !ESTADO_CONFIRMADA.equals(estadoActual)) {
            throw new IllegalArgumentException("Solo puedes cancelar citas pendientes o confirmadas");
        }

        cita.setEstado(ESTADO_CANCELADA);
        cita.setMotivoEstado("Cancelada por cliente");
        cita.setRecordatorioEnviado(true);
        citaRepository.save(cita);
    }

    public List<LocalDateTime> listarHorariosOcupados(Long idBarbero, LocalDate fecha) {
        return listarHorariosOcupados(idBarbero, fecha, null);
    }

    public List<LocalDateTime> listarHorariosOcupados(Long idBarbero, LocalDate fecha, Long excluirCitaId) {
        if (idBarbero == null || fecha == null) {
            throw new IllegalArgumentException("Debes indicar barbero y fecha");
        }

        LocalDateTime inicio = fecha.atStartOfDay();
        LocalDateTime fin = fecha.atTime(LocalTime.MAX);
        return citaRepository
                .findByBarbero_IdUsuarioAndFechaHoraBetweenAndEstadoInOrderByFechaHoraAsc(
                        idBarbero, inicio, fin, ESTADOS_ACTIVOS)
                .stream()
                .filter(cita -> excluirCitaId == null || !excluirCitaId.equals(cita.getIdCita()))
                .map(Cita::getFechaHora)
                .toList();
    }

    public Cita reprogramarPorCliente(Long idCita, Long idCliente, LocalDateTime nuevaFechaHora) {
        if (nuevaFechaHora == null || !nuevaFechaHora.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("La nueva fecha y hora deben ser futuras");
        }

        Cita cita = citaRepository.findById(idCita)
                .orElseThrow(() -> new IllegalArgumentException("La cita no existe"));

        if (cita.getCliente() == null || !idCliente.equals(cita.getCliente().getIdCliente())) {
            throw new IllegalArgumentException("No puedes modificar una cita que no es tuya");
        }

        String estadoActual = cita.getEstado();
        if (!ESTADO_PENDIENTE.equals(estadoActual) && !ESTADO_CONFIRMADA.equals(estadoActual)) {
            throw new IllegalArgumentException("Solo puedes reprogramar citas pendientes o confirmadas");
        }

        Long idBarbero = cita.getBarbero().getIdUsuario();
        boolean horarioOcupado = citaRepository.existsByBarbero_IdUsuarioAndFechaHoraAndEstadoInAndIdCitaNot(
                idBarbero, nuevaFechaHora, ESTADOS_ACTIVOS, idCita);
        if (horarioOcupado) {
            throw new IllegalArgumentException("Ese horario ya está ocupado para el barbero seleccionado");
        }

        cita.setFechaHora(nuevaFechaHora);
        // Si ya estaba confirmada, vuelve a pendiente para que el barbero la confirme de nuevo
        if (ESTADO_CONFIRMADA.equals(estadoActual)) {
            cita.setEstado(ESTADO_PENDIENTE);
        }
        cita.setMotivoEstado(null);
        cita.setRecordatorioEnviado(false);
        return citaRepository.save(cita);
    }

    public void cambiarEstadoPorBarbero(Long idCita, Long idBarbero, String nuevoEstado) {
        cambiarEstadoPorBarbero(idCita, idBarbero, nuevoEstado, null);
    }

    public void cambiarEstadoPorBarbero(Long idCita, Long idBarbero, String nuevoEstado, String motivo) {
        if (nuevoEstado == null || !ESTADOS_BARBERO.contains(nuevoEstado)) {
            throw new IllegalArgumentException("El estado seleccionado no es válido");
        }

        Cita cita = citaRepository.findById(idCita)
                .orElseThrow(() -> new IllegalArgumentException("La cita no existe"));

        if (cita.getBarbero() == null || !idBarbero.equals(cita.getBarbero().getIdUsuario())) {
            throw new IllegalArgumentException("No puedes modificar una cita que no te pertenece");
        }

        String estadoActual = cita.getEstado();
        boolean yaPaso = cita.getFechaHora() != null && !cita.getFechaHora().isAfter(LocalDateTime.now());
        boolean activa = ESTADO_PENDIENTE.equals(estadoActual) || ESTADO_CONFIRMADA.equals(estadoActual);

        boolean transicionValida = switch (nuevoEstado) {
            case ESTADO_CONFIRMADA -> ESTADO_PENDIENTE.equals(estadoActual);
            case ESTADO_ATENDIDA -> ESTADO_CONFIRMADA.equals(estadoActual)
                    || (ESTADO_PENDIENTE.equals(estadoActual) && yaPaso);
            case ESTADO_NO_ASISTIO -> activa && yaPaso;
            case ESTADO_CANCELADA -> activa;
            default -> false;
        };

        if (!transicionValida) {
            throw new IllegalArgumentException("No se puede cambiar la cita de " + estadoActual + " a " + nuevoEstado);
        }

        cita.setEstado(nuevoEstado);
        cita.setMotivoEstado(normalizarMotivo(motivo, nuevoEstado));
        cita.setRecordatorioEnviado(!ESTADO_PENDIENTE.equals(nuevoEstado) && !ESTADO_CONFIRMADA.equals(nuevoEstado));
        citaRepository.save(cita);
    }

    private String normalizarMotivo(String motivo, String nuevoEstado) {
        String valor = motivo == null ? null : motivo.trim();
        if (valor == null || valor.isBlank()) {
            return (ESTADO_CANCELADA.equals(nuevoEstado) || ESTADO_NO_ASISTIO.equals(nuevoEstado))
                    ? "Sin motivo especificado"
                    : null;
        }
        return valor;
    }

    public void eliminar(Long id) {
        citaRepository.deleteById(id);
    }
}
