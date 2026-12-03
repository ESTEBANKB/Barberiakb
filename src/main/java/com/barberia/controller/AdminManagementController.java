package com.barberia.controller;

import com.barberia.entity.Producto;
import com.barberia.entity.Rol;
import com.barberia.entity.Servicio;
import com.barberia.entity.Usuario;
import com.barberia.service.ProductoService;
import com.barberia.service.RolService;
import com.barberia.service.ServicioService;
import com.barberia.service.UsuarioService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Optional;

@Controller
public class AdminManagementController {

    @Autowired
    private ServicioService servicioService;

    @Autowired
    private ProductoService productoService;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private RolService rolService;

    @PostMapping("/admin/servicios/{id}/editar")
    public String editarServicio(@PathVariable Long id,
                                 @RequestParam String nombre,
                                 @RequestParam String descripcion,
                                 @RequestParam Integer duracionMinutos,
                                 @RequestParam BigDecimal precio,
                                 @RequestParam(defaultValue = "true") Boolean activo,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        if (!tienePermiso(session, "SERVICIOS")) {
            return "redirect:/inicio_seccion.html";
        }

        Optional<Servicio> servicioOpt = servicioService.obtenerPorId(id);
        if (servicioOpt.isPresent()) {
            Servicio servicio = servicioOpt.get();
            servicio.setNombre(nombre);
            servicio.setDescripcion(descripcion);
            servicio.setDuracionMinutos(duracionMinutos);
            servicio.setPrecio(precio);
            servicio.setActivo(activo);
            servicioService.guardar(servicio);
        }

        redirectAttributes.addAttribute("mensaje", "Servicio actualizado");
        return "redirect:/servicios-admin.html";
    }

    @PostMapping("/admin/productos/{id}/editar")
    public String editarProducto(@PathVariable Long id,
                                 @RequestParam String nombre,
                                 @RequestParam String descripcion,
                                 @RequestParam BigDecimal precio,
                                 @RequestParam Integer stock,
                                 @RequestParam(defaultValue = "true") Boolean activo,
                                 @RequestParam(value = "foto", required = false) MultipartFile foto,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        if (!tienePermiso(session, "PRODUCTOS")) {
            return "redirect:/inicio_seccion.html";
        }

        Optional<Producto> productoOpt = productoService.obtenerPorId(id);
        if (productoOpt.isPresent()) {
            Producto producto = productoOpt.get();
            producto.setNombre(nombre);
            producto.setDescripcion(descripcion);
            producto.setPrecio(precio);
            producto.setStock(stock);
            producto.setActivo(activo);
            String fotoGuardada = guardarFotoProducto(foto);
            if (fotoGuardada != null) {
                producto.setFotoUrl(fotoGuardada);
            }
            productoService.guardar(producto);
        }

        redirectAttributes.addAttribute("mensaje", "Producto actualizado");
        return "redirect:/productos-admin.html";
    }

    @PostMapping("/admin/usuarios/{id}/editar")
    public String editarUsuario(@PathVariable Long id,
                                @RequestParam String documento,
                                @RequestParam String nombres,
                                @RequestParam String apellidos,
                                @RequestParam String correo,
                                @RequestParam String telefono,
                                @RequestParam String password,
                                @RequestParam String rol,
                                @RequestParam(defaultValue = "true") Boolean activo,
                                HttpSession session,
                                RedirectAttributes redirectAttributes) {
        if (!tienePermiso(session, "USUARIOS")) {
            return "redirect:/inicio_seccion.html";
        }

        Optional<Usuario> usuarioOpt = usuarioService.obtenerPorId(id);
        if (usuarioOpt.isEmpty()) {
            redirectAttributes.addAttribute("mensaje", "Usuario no encontrado");
            return "redirect:/usuarios-admin.html";
        }

        Usuario usuario = usuarioOpt.get();
        if (esCliente(usuario)) {
            redirectAttributes.addAttribute("mensaje",
                    "El perfil de un cliente no se edita desde administración; solo se puede suspender o reactivar");
            return "redirect:/usuarios-admin.html";
        }

        if ("CLIENTE".equalsIgnoreCase(rol)) {
            redirectAttributes.addAttribute("mensaje",
                    "No se puede asignar el rol cliente desde administración");
            return "redirect:/usuarios-admin.html";
        }

        Optional<Rol> rolOpt = rolService.obtenerPorCodigo(rol.toUpperCase());
        if (rolOpt.isEmpty()) {
            redirectAttributes.addAttribute("mensaje", "El rol seleccionado no existe");
            return "redirect:/usuarios-admin.html";
        }

        usuario.setDocumento(documento);
        usuario.setNombres(nombres);
        usuario.setApellidos(apellidos);
        usuario.setCorreo(correo);
        usuario.setTelefono(telefono);
        usuario.setActivo(activo);
        usuario.setRol(rolOpt.get());
        if (password != null && !password.isBlank()) {
            usuario.setPasswordHash(password);
        }

        usuarioService.guardar(usuario);
        redirectAttributes.addAttribute("mensaje", "Usuario actualizado");
        return "redirect:/usuarios-admin.html";
    }

    @GetMapping("/admin/usuarios/{id}/suspender")
    public String suspenderUsuario(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        return cambiarEstadoUsuario(id, false, session, redirectAttributes);
    }

    @GetMapping("/admin/usuarios/{id}/reactivar")
    public String reactivarUsuario(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        return cambiarEstadoUsuario(id, true, session, redirectAttributes);
    }

    /** Compatibilidad con enlaces antiguos. */
    @GetMapping("/admin/usuarios/{id}/desactivar")
    public String desactivarUsuario(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        return suspenderUsuario(id, session, redirectAttributes);
    }

    private String cambiarEstadoUsuario(Long id, boolean activo, HttpSession session, RedirectAttributes redirectAttributes) {
        if (!tienePermiso(session, "USUARIOS")) {
            return "redirect:/inicio_seccion.html";
        }

        Optional<Usuario> usuarioOpt = usuarioService.obtenerPorId(id);
        if (usuarioOpt.isEmpty()) {
            redirectAttributes.addAttribute("mensaje", "Usuario no encontrado");
            return "redirect:/usuarios-admin.html";
        }

        Usuario usuario = usuarioOpt.get();
        usuario.setActivo(activo);
        usuarioService.guardar(usuario);

        if (esCliente(usuario)) {
            redirectAttributes.addAttribute("mensaje",
                    activo ? "Cliente reactivado" : "Cliente suspendido (no podrá iniciar sesión)");
        } else {
            redirectAttributes.addAttribute("mensaje",
                    activo ? "Usuario reactivado" : "Usuario suspendido");
        }
        return "redirect:/usuarios-admin.html";
    }

    private String guardarFotoProducto(MultipartFile foto) {
        if (foto == null || foto.isEmpty()) {
            return null;
        }

        try {
            String nombreArchivo = System.currentTimeMillis() + "-" + StringUtils.cleanPath(foto.getOriginalFilename());
            Path directorio = Paths.get("./uploads/productos").toAbsolutePath().normalize();
            Files.createDirectories(directorio);
            Path destino = directorio.resolve(nombreArchivo).normalize();
            Files.copy(foto.getInputStream(), destino, StandardCopyOption.REPLACE_EXISTING);
            return "/uploads/productos/" + nombreArchivo;
        } catch (IOException e) {
            throw new IllegalArgumentException("No se pudo guardar la foto del producto", e);
        }
    }

    private boolean esCliente(Usuario usuario) {
        return usuario.getRol() != null && "CLIENTE".equalsIgnoreCase(usuario.getRol().getCodigo());
    }

    private boolean tienePermiso(HttpSession session, String modulo) {
        Object rol = session.getAttribute("rolUsuario");
        if ("ADMIN".equalsIgnoreCase(String.valueOf(rol))) {
            return true;
        }

        Boolean permiso = switch (modulo) {
            case "SERVICIOS" -> (Boolean) session.getAttribute("puedeGestionarServicios");
            case "PRODUCTOS" -> (Boolean) session.getAttribute("puedeGestionarProductos");
            case "USUARIOS" -> (Boolean) session.getAttribute("puedeGestionarUsuarios");
            default -> false;
        };
        return Boolean.TRUE.equals(permiso);
    }
}

