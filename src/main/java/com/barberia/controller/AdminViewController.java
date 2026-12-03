package com.barberia.controller;

import com.barberia.entity.Producto;
import com.barberia.entity.Servicio;
import com.barberia.entity.Usuario;
import com.barberia.service.ClienteService;
import com.barberia.service.PermisoService;
import com.barberia.service.ProductoService;
import com.barberia.service.ServicioService;
import com.barberia.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Controller
public class AdminViewController {

    @Autowired
    private ServicioService servicioService;

    @Autowired
    private ProductoService productoService;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private PermisoService permisoService;

    @Autowired
    private ClienteService clienteService;

    @GetMapping("/servicios-admin.html")
    public String servicios(Model model) {
        List<Servicio> servicios = servicioService.obtenerTodos();
        model.addAttribute("servicios", servicios);
        return "servicios-admin";
    }

    @GetMapping("/productos-admin.html")
    public String productos(Model model) {
        List<Producto> productos = productoService.obtenerTodos();
        model.addAttribute("productos", productos);
        return "productos-admin";
    }

    @GetMapping("/usuarios-admin.html")
    public String usuarios(Model model, @org.springframework.web.bind.annotation.RequestParam(required = false) String q) {
        List<Usuario> usuarios = usuarioService.obtenerTodos();
        List<Usuario> personal = usuarios.stream()
                .filter(u -> !esCliente(u))
                .toList();

        List<Usuario> clientes = clienteService.buscarPorTexto(q).stream()
                .map(cliente -> cliente.getUsuario() != null ? cliente.getUsuario() : null)
                .filter(java.util.Objects::nonNull)
                .toList();

        if (q == null || q.isBlank()) {
            clientes = usuarios.stream()
                    .filter(this::esCliente)
                    .toList();
        }

        Map<Long, Set<String>> permisosPorUsuario = new HashMap<>();
        for (Usuario usuario : personal) {
            if (usuario.getIdUsuario() != null) {
                permisosPorUsuario.put(usuario.getIdUsuario(), permisoService.codigosPorRol(usuario.getRol()));
            }
        }
        model.addAttribute("personal", personal);
        model.addAttribute("clientes", clientes);
        model.addAttribute("consultaCliente", q);
        model.addAttribute("permisosPorUsuario", permisosPorUsuario);
        return "usuarios-admin";
    }

    private boolean esCliente(Usuario usuario) {
        return usuario.getRol() != null && "CLIENTE".equalsIgnoreCase(usuario.getRol().getCodigo());
    }
}

