package com.barberia.config;

import com.barberia.entity.Usuario;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String uri = request.getRequestURI();
        if (esRutaPublica(uri)) {
            return true;
        }

        HttpSession session = request.getSession(false);
        Usuario usuario = usuarioSesion(session);

        if (usuario == null) {
            response.sendRedirect(request.getContextPath() + "/inicio_seccion.html");
            return false;
        }

        String rol = session != null ? String.valueOf(session.getAttribute("rolUsuario")) : "";
        if (!tieneAcceso(uri, rol, session)) {
            response.sendRedirect(request.getContextPath() + "/acceso-denegado.html");
            return false;
        }
        return true;
    }

    private boolean tieneAcceso(String uri, String rol, HttpSession session) {
        if ("ADMIN".equalsIgnoreCase(rol)) {
            return true;
        }
        if (esRuta(uri, "/catalogo") || esRuta(uri, "/catalogo.html")
                || esRuta(uri, "/carrito") || esRuta(uri, "/carrito.html")
                || uri.startsWith("/carrito/")) {
            return "CLIENTE".equalsIgnoreCase(rol) || "CAJERO".equalsIgnoreCase(rol);
        }

        boolean puedeServicios = flag(session, "puedeGestionarServicios");
        boolean puedeProductos = flag(session, "puedeGestionarProductos");
        boolean puedeUsuarios = flag(session, "puedeGestionarUsuarios");
        boolean puedeReportes = flag(session, "puedeVerReportes");

        if (esRuta(uri, "/servicios-admin.html") || uri.startsWith("/admin/servicios")) {
            return puedeServicios;
        }
        if (esRuta(uri, "/productos-admin.html") || uri.startsWith("/admin/productos")) {
            return puedeProductos || "CAJERO".equalsIgnoreCase(rol);
        }
        if (esRuta(uri, "/usuarios-admin.html") || uri.startsWith("/admin/usuarios")) {
            return puedeUsuarios;
        }
        if (esRuta(uri, "/ventas-admin.html") || uri.startsWith("/ventas") || uri.startsWith("/api/ventas")) {
            return "CAJERO".equalsIgnoreCase(rol) || puedeReportes;
        }
        if (esRuta(uri, "/pedidos-cajero.html") || uri.startsWith("/pedidos/")) {
            return "ADMIN".equalsIgnoreCase(rol) || "CAJERO".equalsIgnoreCase(rol);
        }
        if (esRuta(uri, "/admin-dashboard.html") || uri.startsWith("/admin/")) {
            return false;
        }
        if (esRuta(uri, "/barbero-dashboard.html") || esRuta(uri, "/citas-barbero.html")
                || (uri.startsWith("/citas/") && uri.endsWith("/estado"))) {
            return "BARBERO".equalsIgnoreCase(rol);
        }
        if (esRuta(uri, "/cliente-dashboard.html")
                || esRuta(uri, "/agendar-cita.html")
                || esRuta(uri, "/mis-citas.html")
                || uri.equals("/citas/agendar")
                || uri.equals("/citas/horarios-ocupados")
                || (uri.startsWith("/citas/") && uri.endsWith("/cancelar"))
                || (uri.startsWith("/citas/") && uri.endsWith("/reprogramar"))) {
            return "CLIENTE".equalsIgnoreCase(rol);
        }
        if (esRuta(uri, "/chat.html") || uri.startsWith("/api/chat")
                || esRuta(uri, "/mi-perfil.html") || uri.equals("/perfil/actualizar")) {
            return "CLIENTE".equalsIgnoreCase(rol) || "BARBERO".equalsIgnoreCase(rol);
        }
        if (uri.startsWith("/api/") || uri.equals("/logout")) {
            return true;
        }
        return false;
    }

    private boolean esRutaPublica(String uri) {
        return uri == null
                || uri.isBlank()
                || uri.equals("/")
                || uri.equals("/index")
                || uri.equals("/index.html")
                || uri.equals("/login")
                || uri.equals("/registro")
                || uri.equals("/registro.html")
                || uri.equals("/inicio_seccion.html")
                || uri.equals("/recuperar-password")
                || uri.equals("/recuperar-password.html")
                || uri.equals("/buzon-recuperacion")
                || uri.equals("/buzon-recuperacion.html")
                || uri.equals("/restablecer-password")
                || uri.equals("/restablecer-password.html")
                || uri.equals("/acceso-denegado.html")
                || uri.equals("/cortes.html")
                || uri.equals("/catalogo")
                || uri.equals("/catalogo.html")
                || uri.equals("/carrito")
                || uri.equals("/carrito.html")
                || uri.equals("/pedidos-cajero")
                || uri.equals("/pedidos-cajero.html")
                || uri.startsWith("/pedidos/")
                || uri.startsWith("/css/")
                || uri.startsWith("/imagenes/")
                || uri.startsWith("/uploads/")
                || uri.startsWith("/error")
                || uri.equals("/favicon.ico")
                || uri.startsWith("/api/productos")
                || uri.startsWith("/api/clientes")
                || uri.startsWith("/api/ventas");
    }

    private boolean esRuta(String uri, String ruta) {
        return ruta.equalsIgnoreCase(uri);
    }

    private boolean flag(HttpSession session, String nombre) {
        return session != null && Boolean.TRUE.equals(session.getAttribute(nombre));
    }

    private Usuario usuarioSesion(HttpSession session) {
        if (session == null) {
            return null;
        }
        Object usuario = session.getAttribute("usuarioLogueado");
        if (usuario instanceof Usuario usuarioLogueado) {
            return usuarioLogueado;
        }
        return null;
    }
}
