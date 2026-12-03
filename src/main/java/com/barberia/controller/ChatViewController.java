package com.barberia.controller;

import com.barberia.entity.Usuario;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class ChatViewController {

    @GetMapping("/chat.html")
    public String chat(HttpSession session,
                       @RequestParam(value = "citaId", required = false) Long citaId,
                       Model model) {
        Usuario usuario = usuarioSesion(session);
        if (usuario == null) {
            return "redirect:/inicio_seccion.html";
        }

        String rol = String.valueOf(session.getAttribute("rolUsuario"));
        model.addAttribute("usuario", usuario);
        model.addAttribute("rolUsuario", rol);
        model.addAttribute("citaId", citaId);
        model.addAttribute("dashboardUrl",
                "BARBERO".equalsIgnoreCase(rol) ? "/barbero-dashboard.html" : "/cliente-dashboard.html");
        return "chat";
    }

    private Usuario usuarioSesion(HttpSession session) {
        Object attr = session.getAttribute("usuarioLogueado");
        if (attr instanceof Usuario usuario) {
            return usuario;
        }
        return null;
    }
}
