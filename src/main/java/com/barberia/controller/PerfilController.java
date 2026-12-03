package com.barberia.controller;

import com.barberia.entity.Usuario;
import com.barberia.service.PerfilService;
import com.barberia.service.UsuarioService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class PerfilController {

    private final PerfilService perfilService;
    private final UsuarioService usuarioService;

    public PerfilController(PerfilService perfilService, UsuarioService usuarioService) {
        this.perfilService = perfilService;
        this.usuarioService = usuarioService;
    }

    @GetMapping("/mi-perfil.html")
    public String mostrar(HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        Usuario sesion = usuarioSesion(session);
        if (sesion == null || !esClienteOBarbero(session)) {
            return "redirect:/inicio_seccion.html";
        }

        Usuario usuario = usuarioService.obtenerPorId(sesion.getIdUsuario()).orElse(sesion);
        model.addAttribute("usuario", usuario);
        model.addAttribute("rol", String.valueOf(session.getAttribute("rolUsuario")));
        return "mi-perfil";
    }

    @PostMapping("/perfil/actualizar")
    public String actualizar(@RequestParam String nombres,
                             @RequestParam String apellidos,
                             @RequestParam(required = false) String telefono,
                             @RequestParam(required = false) String notas,
                             @RequestParam(required = false) MultipartFile foto,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        Usuario sesion = usuarioSesion(session);
        if (sesion == null || !esClienteOBarbero(session)) {
            return "redirect:/inicio_seccion.html";
        }

        try {
            Usuario actualizado = perfilService.actualizarPerfil(
                    sesion.getIdUsuario(), nombres, apellidos, telefono, notas, foto);
            session.setAttribute("usuarioLogueado", actualizado);
            redirectAttributes.addFlashAttribute("mensaje", "Perfil actualizado correctamente");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/mi-perfil.html";
    }

    private Usuario usuarioSesion(HttpSession session) {
        Object attr = session.getAttribute("usuarioLogueado");
        return attr instanceof Usuario usuario ? usuario : null;
    }

    private boolean esClienteOBarbero(HttpSession session) {
        Object rol = session.getAttribute("rolUsuario");
        String codigo = String.valueOf(rol);
        return "CLIENTE".equalsIgnoreCase(codigo) || "BARBERO".equalsIgnoreCase(codigo);
    }
}
