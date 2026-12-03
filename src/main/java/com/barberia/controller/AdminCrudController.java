package com.barberia.controller;

import com.barberia.entity.Producto;
import com.barberia.entity.Rol;
import com.barberia.entity.Servicio;
import com.barberia.entity.Usuario;
import com.barberia.service.ProductoService;
import com.barberia.service.RolService;
import com.barberia.service.ServicioService;
import com.barberia.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.ModelAttribute;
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
public class AdminCrudController {

    @Autowired
    private ServicioService servicioService;

    @Autowired
    private ProductoService productoService;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private RolService rolService;

    @PostMapping("/admin/servicios/crear")
    public String crearServicio(@ModelAttribute Servicio servicio, RedirectAttributes redirectAttributes) {
        servicio.setActivo(true);
        servicioService.guardar(servicio);
        redirectAttributes.addAttribute("mensaje", "Servicio creado correctamente");
        return "redirect:/servicios-admin.html";
    }

    @PostMapping("/admin/productos/crear")
    public String crearProducto(@RequestParam("nombre") String nombre,
                                @RequestParam("descripcion") String descripcion,
                                @RequestParam("precio") BigDecimal precio,
                                @RequestParam("stock") Integer stock,
                                @RequestParam(value = "foto", required = false) MultipartFile foto,
                                RedirectAttributes redirectAttributes) {
        Producto producto = new Producto();
        producto.setNombre(nombre);
        producto.setDescripcion(descripcion);
        producto.setPrecio(precio);
        producto.setStock(stock);
        producto.setActivo(true);
        producto.setFotoUrl(guardarFotoProducto(foto));
        productoService.guardar(producto);
        redirectAttributes.addAttribute("mensaje", "Producto creado correctamente");
        return "redirect:/productos-admin.html";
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

    @PostMapping("/admin/usuarios/crear")
    public String crearUsuario(@RequestParam("documento") String documento,
                               @RequestParam("nombres") String nombres,
                               @RequestParam("apellidos") String apellidos,
                               @RequestParam("correo") String correo,
                               @RequestParam("telefono") String telefono,
                               @RequestParam("password") String password,
                               @RequestParam("rol") String codigoRol,
                               RedirectAttributes redirectAttributes) {
        if ("CLIENTE".equalsIgnoreCase(codigoRol)) {
            redirectAttributes.addAttribute("mensaje",
                    "Los clientes se registran por el flujo público, no desde administración");
            return "redirect:/usuarios-admin.html";
        }

        Optional<Rol> rolOpt = rolService.obtenerPorCodigo(codigoRol.toUpperCase());

        if (rolOpt.isEmpty()) {
            redirectAttributes.addAttribute("mensaje", "El rol seleccionado no existe");
            return "redirect:/usuarios-admin.html";
        }

        Usuario usuario = new Usuario();
        usuario.setDocumento(documento);
        usuario.setNombres(nombres);
        usuario.setApellidos(apellidos);
        usuario.setCorreo(correo);
        usuario.setTelefono(telefono);
        usuario.setPasswordHash(password);
        usuario.setActivo(true);
        usuario.setRol(rolOpt.get());

        usuarioService.guardar(usuario);
        redirectAttributes.addAttribute("mensaje", "Usuario creado correctamente");
        return "redirect:/usuarios-admin.html";
    }
}

