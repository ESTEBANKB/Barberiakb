package com.barberia.controller;

import com.barberia.entity.Usuario;
import com.barberia.service.ClienteService;
import com.barberia.service.ConfiguracionPagoService;
import com.barberia.service.ProductoService;
import com.barberia.service.VentaService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

@Controller
public class VentaViewController {

    @Autowired
    private VentaService ventaService;

    @Autowired
    private ProductoService productoService;

    @Autowired
    private ClienteService clienteService;

    @Autowired
    private ConfiguracionPagoService configuracionPagoService;

    @GetMapping("/ventas-admin.html")
    public String mostrarVentas(HttpSession session,
                                Model model,
                                @RequestParam(required = false) String fechaDesde,
                                @RequestParam(required = false) String fechaHasta,
                                @RequestParam(required = false, defaultValue = "todos") String metodoPago) {
        if (!puedeGestionarVentas(session)) {
            return "redirect:/inicio_seccion.html";
        }

        LocalDate desde = parseFecha(fechaDesde);
        LocalDate hasta = parseFecha(fechaHasta);
        List<com.barberia.entity.Venta> ventas = ventaService.buscarVentas(desde, hasta, metodoPago);

        model.addAttribute("ventas", ventas);
        model.addAttribute("ventasHoy", ventaService.obtenerDeHoy());
        model.addAttribute("totalHoy", ventaService.totalDeHoy());
        model.addAttribute("productosVendidosHoy", ventaService.productosVendidosHoy());
        model.addAttribute("productos", productoService.obtenerActivos());
        model.addAttribute("clientes", clienteService.obtenerTodos());
        model.addAttribute("esAdmin", tieneRol(session, "ADMIN"));
        model.addAttribute("fechaDesde", fechaDesde);
        model.addAttribute("fechaHasta", fechaHasta);
        model.addAttribute("metodoPago", metodoPago);
        model.addAttribute("totalesPorMetodo", ventaService.totalPorMetodoPago(ventas));
        model.addAttribute("productosMasVendidos", ventaService.productosMasVendidos(ventas));
        model.addAttribute("ventasPorDia", ventaService.ventasPorDia(desde, hasta));
        model.addAttribute("configPago", configuracionPagoService.obtener());
        return "ventas-admin";
    }

    @PostMapping("/admin/pagos/configurar")
    public String configurarPagoTransferencia(@RequestParam String numeroCuenta,
                                              @RequestParam(required = false) MultipartFile qrPago,
                                              HttpSession session,
                                              RedirectAttributes redirectAttributes) {
        if (!tieneRol(session, "ADMIN")) {
            return "redirect:/acceso-denegado.html";
        }
        try {
            configuracionPagoService.guardar(numeroCuenta, qrPago);
            redirectAttributes.addFlashAttribute("mensaje", "Datos de pago por transferencia actualizados");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/ventas-admin.html";
    }

    @PostMapping("/ventas/registrar")
    public String registrarVenta(@RequestParam(required = false) Long idCliente,
                                 @RequestParam String metodoPago,
                                 @RequestParam(required = false) List<Long> idProducto,
                                 @RequestParam(required = false) List<Integer> cantidad,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        if (!puedeGestionarVentas(session)) {
            return "redirect:/inicio_seccion.html";
        }

        Usuario usuario = usuarioSesion(session);
        try {
            ventaService.registrar(usuario, idCliente, metodoPago, idProducto, cantidad);
            redirectAttributes.addFlashAttribute("mensaje", "Venta registrada correctamente");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/ventas-admin.html";
    }

    @PostMapping("/ventas/anular")
    public String anularVenta(@RequestParam Long idVenta,
                              HttpSession session,
                              RedirectAttributes redirectAttributes) {
        if (!puedeGestionarVentas(session)) {
            return "redirect:/inicio_seccion.html";
        }

        try {
            ventaService.anularVenta(idVenta);
            redirectAttributes.addFlashAttribute("mensaje", "Venta anulada correctamente. El stock fue devuelto.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/ventas-admin.html";
    }

    private boolean puedeGestionarVentas(HttpSession session) {
        return usuarioSesion(session) != null && (tieneRol(session, "ADMIN") || tieneRol(session, "CAJERO"));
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

    private LocalDate parseFecha(String fecha) {
        if (fecha == null || fecha.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(fecha);
        } catch (Exception ex) {
            return null;
        }
    }
}
