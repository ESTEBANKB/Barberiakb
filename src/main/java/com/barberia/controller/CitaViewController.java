package com.barberia.controller;

import com.barberia.dto.DiaCitas;
import com.barberia.entity.Cita;
import com.barberia.entity.Cliente;
import com.barberia.entity.Usuario;
import com.barberia.service.CitaService;
import com.barberia.service.ClienteService;
import com.barberia.service.ServicioService;
import com.barberia.service.UsuarioService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
public class CitaViewController {

    @Autowired
    private CitaService citaService;

    @Autowired
    private ServicioService servicioService;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private ClienteService clienteService;

    @GetMapping("/agendar-cita.html")
    public String mostrarAgendarCita(HttpSession session, Model model) {
        Usuario usuario = usuarioSesion(session);
        if (usuario == null || !tieneRol(session, "CLIENTE")) {
            return "redirect:/inicio_seccion.html";
        }

        model.addAttribute("servicios", servicioService.obtenerActivos());
        model.addAttribute("barberos", usuarioService.obtenerBarberosActivos());
        model.addAttribute("fechaMinima", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm")));
        return "agendar-cita";
    }

    @PostMapping("/citas/agendar")
    public String agendarCita(@RequestParam Long idServicio,
                              @RequestParam Long idBarbero,
                              @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm") LocalDateTime fechaHora,
                              @RequestParam(required = false) String notas,
                              HttpSession session,
                              RedirectAttributes redirectAttributes) {
        Usuario usuario = usuarioSesion(session);
        if (usuario == null || !tieneRol(session, "CLIENTE")) {
            return "redirect:/inicio_seccion.html";
        }

        try {
            citaService.agendar(usuario, idServicio, idBarbero, fechaHora, notas);
            redirectAttributes.addFlashAttribute("mensaje", "Cita agendada correctamente");
            return "redirect:/mis-citas.html";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/agendar-cita.html";
        }
    }

    @GetMapping("/mis-citas.html")
    public String mostrarMisCitas(HttpSession session, Model model) {
        Usuario usuario = usuarioSesion(session);
        if (usuario == null || !tieneRol(session, "CLIENTE")) {
            return "redirect:/inicio_seccion.html";
        }

        Cliente cliente = clienteService.obtenerOCrearDesdeUsuario(usuario);
        model.addAttribute("citas", citaService.listarPorCliente(cliente.getIdCliente()));
        return "mis-citas";
    }

    @PostMapping("/citas/{id}/cancelar")
    public String cancelarCita(@PathVariable Long id,
                               HttpSession session,
                               RedirectAttributes redirectAttributes) {
        Usuario usuario = usuarioSesion(session);
        if (usuario == null || !tieneRol(session, "CLIENTE")) {
            return "redirect:/inicio_seccion.html";
        }

        try {
            Cliente cliente = clienteService.obtenerOCrearDesdeUsuario(usuario);
            citaService.cancelarPorCliente(id, cliente.getIdCliente());
            redirectAttributes.addFlashAttribute("mensaje", "Cita cancelada");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/mis-citas.html";
    }

    @GetMapping("/citas/horarios-ocupados")
    @ResponseBody
    public ResponseEntity<?> horariosOcupados(@RequestParam Long idBarbero,
                                              @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
                                              @RequestParam(required = false) Long excluirCitaId,
                                              HttpSession session) {
        Usuario usuario = usuarioSesion(session);
        if (usuario == null || !tieneRol(session, "CLIENTE")) {
            return ResponseEntity.status(401).body(Map.of("error", "No autorizado"));
        }

        try {
            List<String> ocupados = citaService.listarHorariosOcupados(idBarbero, fecha, excluirCitaId).stream()
                    .map(hora -> hora.format(DateTimeFormatter.ofPattern("HH:mm")))
                    .toList();

            Map<String, Object> respuesta = new LinkedHashMap<>();
            respuesta.put("fecha", fecha.toString());
            respuesta.put("idBarbero", idBarbero);
            respuesta.put("ocupados", ocupados);
            return ResponseEntity.ok(respuesta);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    @GetMapping("/citas/{id}/reprogramar")
    public String mostrarReprogramar(@PathVariable Long id,
                                     HttpSession session,
                                     Model model,
                                     RedirectAttributes redirectAttributes) {
        Usuario usuario = usuarioSesion(session);
        if (usuario == null || !tieneRol(session, "CLIENTE")) {
            return "redirect:/inicio_seccion.html";
        }

        Cliente cliente = clienteService.obtenerOCrearDesdeUsuario(usuario);
        Cita cita = citaService.obtenerPorId(id).orElse(null);
        if (cita == null || cita.getCliente() == null
                || !cliente.getIdCliente().equals(cita.getCliente().getIdCliente())) {
            redirectAttributes.addFlashAttribute("error", "No puedes reprogramar esa cita");
            return "redirect:/mis-citas.html";
        }

        String estado = cita.getEstado();
        if (!CitaService.ESTADO_PENDIENTE.equals(estado) && !CitaService.ESTADO_CONFIRMADA.equals(estado)) {
            redirectAttributes.addFlashAttribute("error", "Solo puedes reprogramar citas pendientes o confirmadas");
            return "redirect:/mis-citas.html";
        }

        model.addAttribute("cita", cita);
        model.addAttribute("fechaMinima", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm")));
        model.addAttribute("fechaActual", cita.getFechaHora() != null
                ? cita.getFechaHora().toLocalDate().toString()
                : LocalDate.now().toString());
        return "reprogramar-cita";
    }

    @PostMapping("/citas/{id}/reprogramar")
    public String reprogramarCita(@PathVariable Long id,
                                  @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm") LocalDateTime fechaHora,
                                  HttpSession session,
                                  RedirectAttributes redirectAttributes) {
        Usuario usuario = usuarioSesion(session);
        if (usuario == null || !tieneRol(session, "CLIENTE")) {
            return "redirect:/inicio_seccion.html";
        }

        try {
            Cliente cliente = clienteService.obtenerOCrearDesdeUsuario(usuario);
            citaService.reprogramarPorCliente(id, cliente.getIdCliente(), fechaHora);
            redirectAttributes.addFlashAttribute("mensaje", "Cita reprogramada correctamente");
            return "redirect:/mis-citas.html";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/citas/" + id + "/reprogramar";
        }
    }

    @GetMapping("/citas-barbero.html")
    public String mostrarCitasBarbero(@RequestParam(defaultValue = "activas") String vista,
                                      @RequestParam(required = false) String fecha,
                                      HttpSession session,
                                      Model model) {
        Usuario usuario = usuarioSesion(session);
        if (usuario == null || !tieneRol(session, "BARBERO")) {
            return "redirect:/inicio_seccion.html";
        }

        boolean historial = "historial".equalsIgnoreCase(vista);
        Long idBarbero = usuario.getIdUsuario();

        LocalDate fechaFiltro = null;
        if (fecha != null && !fecha.isBlank()) {
            try {
                fechaFiltro = LocalDate.parse(fecha);
            } catch (Exception ex) {
                fechaFiltro = null;
            }
        }

        List<Cita> citas = historial
                ? citaService.listarHistorialPorBarbero(idBarbero)
                : citaService.listarActivasPorBarbero(idBarbero);

        List<DiaCitas> diasDisponibles = citaService.construirAgendaPorDia(citas);
        List<Cita> citasVista = fechaFiltro != null ? citaService.filtrarPorDia(citas, fechaFiltro) : citas;
        List<DiaCitas> agenda = citaService.construirAgendaPorDia(citasVista);

        model.addAttribute("vista", historial ? "historial" : "activas");
        model.addAttribute("fechaFiltro", fechaFiltro);
        model.addAttribute("diasDisponibles", diasDisponibles);
        model.addAttribute("agenda", agenda);
        model.addAttribute("totalCitasVista", citasVista.size());
        model.addAttribute("totalCitasBarbero", citas.size());
        model.addAttribute("citasPorCerrar", citaService.listarPorCerrarPorBarbero(idBarbero));
        model.addAttribute("totalPorCerrar", citaService.contarPorCerrarPorBarbero(idBarbero));
        model.addAttribute("ahora", LocalDateTime.now());
        return "citas-barbero";
    }

    @PostMapping("/citas/{id}/estado")
    public String cambiarEstadoCita(@PathVariable Long id,
                                    @RequestParam String estado,
                                    @RequestParam(required = false) String motivo,
                                    @RequestParam(required = false, defaultValue = "activas") String vista,
                                    @RequestParam(required = false) String volver,
                                    @RequestParam(required = false) String fecha,
                                    HttpSession session,
                                    RedirectAttributes redirectAttributes) {
        Usuario usuario = usuarioSesion(session);
        if (usuario == null || !tieneRol(session, "BARBERO")) {
            return "redirect:/inicio_seccion.html";
        }

        try {
            citaService.cambiarEstadoPorBarbero(id, usuario.getIdUsuario(), estado, motivo);
            redirectAttributes.addFlashAttribute("mensaje", "Estado de la cita actualizado");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }

        if ("dashboard".equalsIgnoreCase(volver)) {
            return "redirect:/barbero-dashboard.html";
        }

        String destino = "/citas-barbero.html?vista="
                + ("historial".equalsIgnoreCase(vista) ? "historial" : "activas");
        if (fecha != null && !fecha.isBlank()) {
            destino += "&fecha=" + fecha;
        }
        return "redirect:" + destino;
    }

    private Usuario usuarioSesion(HttpSession session) {
        Object usuario = session.getAttribute("usuarioLogueado");
        if (usuario instanceof Usuario usuarioLogueado) {
            return usuarioLogueado;
        }
        return null;
    }

    private boolean tieneRol(HttpSession session, String rolEsperado) {
        Object rol = session.getAttribute("rolUsuario");
        return rolEsperado.equalsIgnoreCase(String.valueOf(rol));
    }
}
