package com.barberia.controller;

import com.barberia.entity.Cliente;
import com.barberia.entity.Pedido;
import com.barberia.entity.Producto;
import com.barberia.service.ConfiguracionPagoService;
import com.barberia.service.PedidoService;
import com.barberia.service.ProductoService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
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
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Controller
public class StorefrontController {

    private final ProductoService productoService;
    private final PedidoService pedidoService;
    private final ConfiguracionPagoService configuracionPagoService;

    public StorefrontController(ProductoService productoService, PedidoService pedidoService, ConfiguracionPagoService configuracionPagoService) {
        this.productoService = productoService;
        this.pedidoService = pedidoService;
        this.configuracionPagoService = configuracionPagoService;
    }

    @GetMapping({"/catalogo", "/catalogo.html"})
    public String catalogo(Model model,
                           @RequestParam(required = false) String q,
                           HttpSession session) {
        List<Producto> productos = productoService.buscarPorNombre(q);
        model.addAttribute("productos", productos);
        model.addAttribute("consulta", q);
        model.addAttribute("carritoTotal", totalCarrito(carrito(session)));
        return "catalogo-productos";
    }

    @GetMapping({"/carrito", "/carrito.html"})
    public String carrito(Model model, HttpSession session) {
        Map<Long, Integer> carrito = carrito(session);
        List<Producto> productos = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        for (Map.Entry<Long, Integer> entry : carrito.entrySet()) {
            Producto producto = productoService.obtenerPorId(entry.getKey()).orElse(null);
            if (producto != null && Boolean.TRUE.equals(producto.getActivo())) {
                productos.add(producto);
                total = total.add(producto.getPrecio().multiply(BigDecimal.valueOf(entry.getValue())));
            }
        }
        model.addAttribute("items", productos);
        model.addAttribute("carrito", carrito);
        model.addAttribute("total", total);
        model.addAttribute("cantidadItems", carrito.size());
        model.addAttribute("configPago", configuracionPagoService.obtener());
        return "carrito";
    }

    @PostMapping("/carrito/agregar")
    public String agregarAlCarrito(@RequestParam Long idProducto,
                                   @RequestParam(defaultValue = "1") Integer cantidad,
                                   HttpSession session,
                                   RedirectAttributes redirectAttributes) {
        try {
            if (idProducto == null || cantidad == null || cantidad <= 0) {
                throw new IllegalArgumentException("Cantidad inválida");
            }
            Producto producto = productoService.obtenerPorId(idProducto)
                    .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado"));
            if (!Boolean.TRUE.equals(producto.getActivo())) {
                throw new IllegalArgumentException("El producto no está disponible");
            }
            Map<Long, Integer> carrito = carrito(session);
            int stockActual = producto.getStock() == null ? 0 : producto.getStock();
            int actual = carrito.getOrDefault(idProducto, 0);
            if (actual + cantidad > stockActual) {
                throw new IllegalArgumentException("No hay suficiente stock para esa cantidad");
            }
            carrito.put(idProducto, actual + cantidad);
            session.setAttribute("carrito", carrito);
            redirectAttributes.addFlashAttribute("mensaje", producto.getNombre() + " agregado al carrito");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/catalogo.html";
    }

    @PostMapping("/carrito/actualizar")
    public String actualizarCarrito(@RequestParam Long idProducto,
                                    @RequestParam Integer cantidad,
                                    HttpSession session,
                                    RedirectAttributes redirectAttributes) {
        Map<Long, Integer> carrito = carrito(session);
        if (cantidad == null || cantidad <= 0) {
            carrito.remove(idProducto);
        } else {
            Producto producto = productoService.obtenerPorId(idProducto).orElse(null);
            if (producto != null) {
                int stockActual = producto.getStock() == null ? 0 : producto.getStock();
                carrito.put(idProducto, Math.min(cantidad, stockActual));
            }
        }
        session.setAttribute("carrito", carrito);
        return "redirect:/carrito.html";
    }

    @PostMapping("/carrito/quitar")
    public String quitarDelCarrito(@RequestParam Long idProducto, HttpSession session) {
        Map<Long, Integer> carrito = carrito(session);
        carrito.remove(idProducto);
        session.setAttribute("carrito", carrito);
        return "redirect:/carrito.html";
    }

    @PostMapping("/carrito/checkout")
    public String checkout(@RequestParam String nombre,
                           @RequestParam(required = false) String telefono,
                           @RequestParam(required = false) String correo,
                           @RequestParam(required = false) MultipartFile comprobante,
                           HttpSession session,
                           RedirectAttributes redirectAttributes) {
        Map<Long, Integer> carrito = carrito(session);
        if (carrito.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "El carrito está vacío");
            return "redirect:/carrito.html";
        }

        try {
            String comprobanteUrl = guardarComprobante(comprobante);
            Pedido pedido = pedidoService.crearPedido(nombre, telefono, correo, carrito, comprobanteUrl, null);
            session.removeAttribute("carrito");
            redirectAttributes.addFlashAttribute("mensaje",
                    "Pedido registrado correctamente. El cajero revisará la transferencia y organizará el pedido. #" + pedido.getIdPedido());
            return "redirect:/catalogo.html";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/carrito.html";
        }
    }

    @GetMapping({"/pedidos-cajero", "/pedidos-cajero.html"})
    public String pedidosCajero(Model model, HttpSession session) {
        if (!puedeGestionarPedido(session)) {
            return "redirect:/inicio_seccion.html";
        }
        model.addAttribute("pedidos", pedidoService.obtenerTodos());
        return "pedidos-cajero";
    }

    @PostMapping("/pedidos/{id}/estado")
    public String cambiarEstadoPedido(@PathVariable Long id,
                                     @RequestParam String estado,
                                     HttpSession session,
                                     RedirectAttributes redirectAttributes) {
        if (!puedeGestionarPedido(session)) {
            return "redirect:/inicio_seccion.html";
        }
        try {
            pedidoService.actualizarEstado(id, estado);
            redirectAttributes.addFlashAttribute("mensaje", "Estado del pedido actualizado");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/pedidos-cajero.html";
    }

    private Map<Long, Integer> carrito(HttpSession session) {
        Object objeto = session.getAttribute("carrito");
        if (objeto instanceof Map<?, ?> mapa) {
            Map<Long, Integer> carrito = new HashMap<>();
            mapa.forEach((clave, valor) -> {
                if (clave instanceof Number numero && valor instanceof Number cantidad) {
                    carrito.put(numero.longValue(), cantidad.intValue());
                }
            });
            return carrito;
        }
        Map<Long, Integer> nuevo = new HashMap<>();
        session.setAttribute("carrito", nuevo);
        return nuevo;
    }

    private BigDecimal totalCarrito(Map<Long, Integer> carrito) {
        BigDecimal total = BigDecimal.ZERO;
        for (Map.Entry<Long, Integer> entry : carrito.entrySet()) {
            Producto producto = productoService.obtenerPorId(entry.getKey()).orElse(null);
            if (producto != null && entry.getValue() != null && entry.getValue() > 0) {
                total = total.add(producto.getPrecio().multiply(BigDecimal.valueOf(entry.getValue())));
            }
        }
        return total;
    }

    private String guardarComprobante(MultipartFile comprobante) {
        if (comprobante == null || comprobante.isEmpty()) {
            return null;
        }
        try {
            String nombreArchivo = System.currentTimeMillis() + "-" + StringUtils.cleanPath(Objects.requireNonNull(comprobante.getOriginalFilename()));
            Path directorio = Paths.get("./uploads/comprobantes").toAbsolutePath().normalize();
            Files.createDirectories(directorio);
            Path destino = directorio.resolve(nombreArchivo).normalize();
            Files.copy(comprobante.getInputStream(), destino, StandardCopyOption.REPLACE_EXISTING);
            return "/uploads/comprobantes/" + nombreArchivo;
        } catch (IOException e) {
            throw new IllegalArgumentException("No se pudo guardar el comprobante de pago", e);
        }
    }

    private boolean puedeGestionarPedido(HttpSession session) {
        if (session == null) {
            return false;
        }
        Object rol = session.getAttribute("rolUsuario");
        return "ADMIN".equalsIgnoreCase(String.valueOf(rol)) || "CAJERO".equalsIgnoreCase(String.valueOf(rol));
    }
}
