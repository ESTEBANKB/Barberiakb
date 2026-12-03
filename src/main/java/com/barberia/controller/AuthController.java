package com.barberia.controller;

import com.barberia.entity.Usuario;
import com.barberia.service.ClienteService;
import com.barberia.service.PermisoService;
import com.barberia.service.UsuarioService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;
import java.util.Set;

@Controller
public class AuthController {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private ClienteService clienteService;

    @Autowired
    private PermisoService permisoService;

    @PostMapping("/registro")
    public String registrarUsuario(
            @RequestParam("nombres") String nombres,
            @RequestParam("apellidos") String apellidos,
            @RequestParam("correo") String correo,
            @RequestParam("documento") String documento,
            @RequestParam("telefono") String telefono,
            @RequestParam("password") String password,
            @RequestParam("confirmPassword") String confirmPassword,
            RedirectAttributes redirectAttributes) {

        try {
            clienteService.registrarClientePublico(
                    nombres, apellidos, correo, documento, telefono, password, confirmPassword);
            redirectAttributes.addAttribute("mensaje", "Cuenta creada correctamente. Ya puedes iniciar sesión");
            return "redirect:/inicio_seccion.html";
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirectAttributes.addAttribute("error", ex.getMessage());
            return "redirect:/registro.html";
        }
    }

    @PostMapping("/login")
    public String iniciarSesion(
            @RequestParam("correo") String correo,
            @RequestParam("password") String password,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Optional<Usuario> usuarioOpt = usuarioService.obtenerPorCorreo(correo);

        if (usuarioOpt.isPresent()) {
            Usuario usuario = usuarioOpt.get();
            boolean passwordValida = usuarioService.claveValida(usuario, password);
            boolean activo = Boolean.TRUE.equals(usuario.getActivo());

            if (activo && passwordValida) {
                usuarioService.actualizarHashSiEsPlano(usuario, password);
                session.setAttribute("usuarioLogueado", usuario);

                if (usuario.getRol() != null) {
                    String codigoRol = usuario.getRol().getCodigo();
                    Set<String> permisos = permisoService.codigosPorRol(usuario.getRol());
                    session.setAttribute("rolUsuario", codigoRol);
                    session.setAttribute("permisosUsuario", permisos);
                    session.setAttribute("puedeGestionarServicios",
                            "ADMIN".equalsIgnoreCase(codigoRol) || permisoService.tiene(permisos, PermisoService.GESTIONAR_SERVICIOS));
                    session.setAttribute("puedeGestionarProductos",
                            "ADMIN".equalsIgnoreCase(codigoRol) || permisoService.tiene(permisos, PermisoService.GESTIONAR_PRODUCTOS));
                    session.setAttribute("puedeGestionarUsuarios",
                            "ADMIN".equalsIgnoreCase(codigoRol) || permisoService.tiene(permisos, PermisoService.GESTIONAR_USUARIOS));
                    session.setAttribute("puedeVerReportes",
                            "ADMIN".equalsIgnoreCase(codigoRol) || permisoService.tiene(permisos, PermisoService.VER_REPORTES));

                    return switch (codigoRol) {
                        case "ADMIN" -> "redirect:/admin-dashboard.html";
                        case "BARBERO" -> "redirect:/barbero-dashboard.html";
                        case "CAJERO" -> "redirect:/ventas-admin.html";
                        case "CLIENTE" -> "redirect:/cliente-dashboard.html";
                        default -> "redirect:/index.html";
                    };
                }
            }
        }

        redirectAttributes.addAttribute("error", "Correo o contraseña incorrectos");
        return "redirect:/inicio_seccion.html";
    }

    @GetMapping("/logout")
    public String cerrarSesion(HttpSession session) {
        session.invalidate();
        return "redirect:/inicio_seccion.html";
    }
}

