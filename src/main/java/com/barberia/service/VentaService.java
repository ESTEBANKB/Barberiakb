package com.barberia.service;

import com.barberia.entity.Cliente;
import com.barberia.entity.Producto;
import com.barberia.entity.Usuario;
import com.barberia.entity.Venta;
import com.barberia.entity.VentaDetalle;
import com.barberia.repository.ProductoRepository;
import com.barberia.repository.UsuarioRepository;
import com.barberia.repository.VentaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;

@Service
@Transactional
public class VentaService {

    private static final Set<String> METODOS_PAGO = Set.of("efectivo", "tarjeta", "transferencia");

    private final VentaRepository ventaRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;
    private final ClienteService clienteService;

    public VentaService(VentaRepository ventaRepository,
                        ProductoRepository productoRepository,
                        UsuarioRepository usuarioRepository,
                        ClienteService clienteService) {
        this.ventaRepository = ventaRepository;
        this.productoRepository = productoRepository;
        this.usuarioRepository = usuarioRepository;
        this.clienteService = clienteService;
    }

    public List<Venta> obtenerTodas() {
        return ventaRepository.findAllByOrderByFechaVentaDesc();
    }

    public List<Venta> obtenerDeHoy() {
        LocalDateTime inicio = LocalDate.now().atStartOfDay();
        LocalDateTime fin = LocalDate.now().atTime(LocalTime.MAX);
        return ventaRepository.findByFechaVentaBetweenOrderByFechaVentaDesc(inicio, fin);
    }

    public List<Venta> buscarVentas(LocalDate fechaDesde, LocalDate fechaHasta, String metodoPago) {
        List<Venta> ventas = obtenerTodas();
        List<Venta> filtradas = new ArrayList<>();
        for (Venta venta : ventas) {
            if (venta.getFechaVenta() == null) {
                continue;
            }
            LocalDate fechaVenta = venta.getFechaVenta().toLocalDate();
            boolean coincideDesde = fechaDesde == null || !fechaVenta.isBefore(fechaDesde);
            boolean coincideHasta = fechaHasta == null || !fechaVenta.isAfter(fechaHasta);
            boolean coincideMetodo = metodoPago == null || metodoPago.isBlank() || "todos".equalsIgnoreCase(metodoPago)
                    || (venta.getMetodoPago() != null && venta.getMetodoPago().equalsIgnoreCase(metodoPago));
            if (coincideDesde && coincideHasta && coincideMetodo) {
                filtradas.add(venta);
            }
        }
        return filtradas;
    }

    public Optional<Venta> obtenerPorId(Long id) {
        return ventaRepository.findById(id);
    }

    public Venta guardar(Venta venta) {
        return ventaRepository.save(venta);
    }

    public Venta registrar(Usuario usuario, Long idCliente, String metodoPago, List<Long> idsProducto, List<Integer> cantidades) {
        if (usuario == null) {
            throw new IllegalArgumentException("Debes iniciar sesión para registrar una venta");
        }
        if (metodoPago == null || !METODOS_PAGO.contains(metodoPago.toLowerCase())) {
            throw new IllegalArgumentException("Selecciona un método de pago válido");
        }
        if (idsProducto == null || cantidades == null || idsProducto.size() != cantidades.size()) {
            throw new IllegalArgumentException("Los productos de la venta no son válidos");
        }

        Map<Long, Integer> cantidadesPorProducto = new LinkedHashMap<>();
        for (int i = 0; i < idsProducto.size(); i++) {
            Long idProducto = idsProducto.get(i);
            Integer cantidad = cantidades.get(i);
            if (idProducto == null || cantidad == null || cantidad <= 0) {
                continue;
            }
            cantidadesPorProducto.merge(idProducto, cantidad, Integer::sum);
        }

        if (cantidadesPorProducto.isEmpty()) {
            throw new IllegalArgumentException("Agrega al menos un producto a la venta");
        }

        Usuario cajero = usuarioRepository.findById(usuario.getIdUsuario())
                .orElseThrow(() -> new IllegalArgumentException("El usuario de la venta no existe"));

        Cliente cliente = null;
        if (idCliente != null) {
            cliente = clienteService.obtenerPorId(idCliente)
                    .orElseThrow(() -> new IllegalArgumentException("El cliente seleccionado no existe"));
        }

        Venta nuevaVenta = new Venta();
        nuevaVenta.setUsuario(cajero);
        nuevaVenta.setCliente(cliente);
        nuevaVenta.setMetodoPago(metodoPago.toLowerCase());
        nuevaVenta.setFechaVenta(LocalDateTime.now());

        BigDecimal total = BigDecimal.ZERO;
        for (Map.Entry<Long, Integer> linea : cantidadesPorProducto.entrySet()) {
            Producto producto = productoRepository.findById(linea.getKey())
                    .orElseThrow(() -> new IllegalArgumentException("Uno de los productos no existe"));
            if (!Boolean.TRUE.equals(producto.getActivo())) {
                throw new IllegalArgumentException("El producto " + producto.getNombre() + " no está activo");
            }

            int cantidad = linea.getValue();
            int stockActual = producto.getStock() == null ? 0 : producto.getStock();
            if (stockActual < cantidad) {
                throw new IllegalArgumentException("No hay stock suficiente de " + producto.getNombre());
            }

            producto.setStock(stockActual - cantidad);
            productoRepository.save(producto);

            BigDecimal precio = producto.getPrecio();
            BigDecimal subtotal = precio.multiply(BigDecimal.valueOf(cantidad));

            VentaDetalle detalle = new VentaDetalle();
            detalle.setProducto(producto);
            detalle.setCantidad(cantidad);
            detalle.setPrecioUnitario(precio);
            detalle.setSubtotal(subtotal);
            nuevaVenta.addDetalle(detalle);
            total = total.add(subtotal);
        }

        nuevaVenta.setTotal(total);
        return ventaRepository.save(nuevaVenta);
    }

    public void anularVenta(Long idVenta) {
        Venta venta = ventaRepository.findById(idVenta)
                .orElseThrow(() -> new IllegalArgumentException("La venta no existe"));

        if (venta.getDetalles() != null) {
            for (VentaDetalle detalle : venta.getDetalles()) {
                if (detalle == null || detalle.getProducto() == null) {
                    continue;
                }
                Producto producto = detalle.getProducto();
                int cantidadActual = detalle.getCantidad() == null ? 0 : detalle.getCantidad();
                int stockActual = producto.getStock() == null ? 0 : producto.getStock();
                producto.setStock(stockActual + cantidadActual);
                productoRepository.save(producto);
            }
        }

        ventaRepository.delete(venta);
    }

    public Map<String, BigDecimal> totalPorMetodoPago(List<Venta> ventas) {
        Map<String, BigDecimal> resultados = new LinkedHashMap<>();
        resultados.put("efectivo", BigDecimal.ZERO);
        resultados.put("tarjeta", BigDecimal.ZERO);
        resultados.put("transferencia", BigDecimal.ZERO);

        for (Venta venta : ventas) {
            if (venta == null || venta.getMetodoPago() == null || venta.getTotal() == null) {
                continue;
            }
            String metodo = venta.getMetodoPago().toLowerCase();
            if (resultados.containsKey(metodo)) {
                resultados.put(metodo, resultados.get(metodo).add(venta.getTotal()));
            }
        }
        return resultados;
    }

    public Map<LocalDate, BigDecimal> ventasPorDia(LocalDate fechaDesde, LocalDate fechaHasta) {
        Map<LocalDate, BigDecimal> resumen = new TreeMap<>();
        List<Venta> ventas = buscarVentas(fechaDesde, fechaHasta, null);
        for (Venta venta : ventas) {
            if (venta.getFechaVenta() == null || venta.getTotal() == null) {
                continue;
            }
            LocalDate fecha = venta.getFechaVenta().toLocalDate();
            resumen.merge(fecha, venta.getTotal(), BigDecimal::add);
        }
        return resumen;
    }

    public List<Map.Entry<String, Integer>> productosMasVendidos(List<Venta> ventas) {
        Map<String, Integer> cantidades = new LinkedHashMap<>();
        for (Venta venta : ventas) {
            if (venta.getDetalles() == null) {
                continue;
            }
            for (VentaDetalle detalle : venta.getDetalles()) {
                if (detalle == null || detalle.getProducto() == null || detalle.getCantidad() == null) {
                    continue;
                }
                String nombreProducto = detalle.getProducto().getNombre();
                cantidades.merge(nombreProducto, detalle.getCantidad(), Integer::sum);
            }
        }

        return cantidades.entrySet().stream()
                .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
                .limit(5)
                .toList();
    }

    public BigDecimal totalDeHoy() {
        BigDecimal total = BigDecimal.ZERO;
        for (Venta ventaHoy : obtenerDeHoy()) {
            if (ventaHoy.getTotal() != null) {
                total = total.add(ventaHoy.getTotal());
            }
        }
        return total;
    }

    public int productosVendidosHoy() {
        int vendidos = 0;
        for (Venta ventaHoy : obtenerDeHoy()) {
            List<VentaDetalle> detalles = ventaHoy.getDetalles();
            if (detalles == null) {
                continue;
            }
            for (VentaDetalle detalle : detalles) {
                vendidos += detalle.getCantidad() == null ? 0 : detalle.getCantidad();
            }
        }
        return vendidos;
    }

    public void eliminar(Long id) {
        anularVenta(id);
    }
}
