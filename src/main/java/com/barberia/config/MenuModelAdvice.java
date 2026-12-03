package com.barberia.config;

import com.barberia.entity.Menu;
import com.barberia.entity.Usuario;
import com.barberia.service.MenuService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.List;

@ControllerAdvice
public class MenuModelAdvice {

    private final MenuService menuService;

    public MenuModelAdvice(MenuService menuService) {
        this.menuService = menuService;
    }

    @ModelAttribute("menusNav")
    public List<Menu> menusNav(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("rolUsuario") == null) {
            return List.of();
        }
        return menuService.listarVisiblesPorRol(String.valueOf(session.getAttribute("rolUsuario")));
    }

    @ModelAttribute("usuarioNav")
    public Usuario usuarioNav(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        Object usuario = session.getAttribute("usuarioLogueado");
        return usuario instanceof Usuario u ? u : null;
    }

    @ModelAttribute("rolNav")
    public String rolNav(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("rolUsuario") == null) {
            return null;
        }
        return String.valueOf(session.getAttribute("rolUsuario"));
    }
}
