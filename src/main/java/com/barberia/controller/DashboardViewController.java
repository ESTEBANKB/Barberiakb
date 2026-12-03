package com.barberia.controller;

import com.barberia.entity.Cliente;
import com.barberia.entity.Usuario;
import com.barberia.service.CitaService;
import com.barberia.service.ClienteService;
import com.barberia.service.ProductoService;
import com.barberia.service.ServicioService;
import com.barberia.service.UsuarioService;
import com.barberia.service.VentaService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDateTime;

@Controller
public class DashboardViewController {

    private final UsuarioService usuarioService;
    private final ServicioService servicioService;
    private final ProductoService productoService;
    private final CitaService citaService;
    private final ClienteService clienteService;
    private final VentaService ventaService;

    public DashboardViewController(UsuarioService usuarioService,
                                   ServicioService servicioService,
                                   ProductoService productoService,
                                   CitaService citaService,
                                   ClienteService clienteService,
                                   VentaService ventaService) {
        this.usuarioService = usuarioService;
        this.servicioService = servicioService;
        this.productoService = productoService;
        this.citaService = citaService;
        this.clienteService = clienteService;
        this.ventaService = ventaService;
    }

    @GetMapping("/admin-dashboard.html")
    public String adminDashboard(HttpSession session, Model model) {
        Usuario usuario = usuarioSesion(session);
        if (usuario == null || !tieneRol(session, "ADMIN")) {
            return "redirect:/inicio_seccion.html";
        }

        model.addAttribute("usuario", usuario);
        model.addAttribute("totalUsuarios", usuarioService.obtenerTodos().size());
        model.addAttribute("totalServicios", servicioService.obtenerTodos().size());
        model.addAttribute("totalProductos", productoService.obtenerTodos().size());
        model.addAttribute("citasPendientes", citaService.contarPorEstado("pendiente"));
        model.addAttribute("totalHoy", ventaService.totalDeHoy());
        model.addAttribute("ventasHoy", ventaService.obtenerDeHoy().size());
        return "admin-dashboard";
    }

    @GetMapping("/cliente-dashboard.html")
    public String clienteDashboard(HttpSession session, Model model) {
        Usuario usuario = usuarioSesion(session);
        if (usuario == null || !tieneRol(session, "CLIENTE")) {
            return "redirect:/inicio_seccion.html";
        }

        Cliente cliente = clienteService.obtenerOCrearDesdeUsuario(usuario);
        model.addAttribute("usuario", usuario);
        model.addAttribute("citasProximas", citaService.listarProximasPorCliente(cliente.getIdCliente()));
        return "cliente-dashboard";
    }

    @GetMapping("/barbero-dashboard.html")
    public String barberoDashboard(HttpSession session, Model model) {
        Usuario usuario = usuarioSesion(session);
        if (usuario == null || !tieneRol(session, "BARBERO")) {
            return "redirect:/inicio_seccion.html";
        }

        Long idBarbero = usuario.getIdUsuario();
        model.addAttribute("usuario", usuario);
        model.addAttribute("citasHoy", citaService.listarHoyPorBarbero(idBarbero));
        model.addAttribute("citasProximas", citaService.listarProximasActivasPorBarbero(idBarbero));
        model.addAttribute("citasPorCerrar", citaService.listarPorCerrarPorBarbero(idBarbero));
        model.addAttribute("totalPorCerrar", citaService.contarPorCerrarPorBarbero(idBarbero));
        model.addAttribute("ahora", LocalDateTime.now());
        return "barbero-dashboard";
    }

    @GetMapping("/cortes.html")
    public String cortes(HttpSession session, Model model) {
        model.addAttribute("servicios", servicioService.obtenerActivos());
        model.addAttribute("sesionCliente", tieneRol(session, "CLIENTE"));
        return "cortes";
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
