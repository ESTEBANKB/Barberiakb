package com.barberia.service;

import com.barberia.entity.Cliente;
import com.barberia.entity.Pedido;
import com.barberia.entity.PedidoDetalle;
import com.barberia.entity.Producto;
import com.barberia.repository.PedidoRepository;
import com.barberia.repository.ProductoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Service
@Transactional
public class PedidoService {

    private static final Set<String> ESTADOS_VALIDOS = Set.of("PENDIENTE", "PAGADO", "EN_PREPARACION", "LISTO", "ENTREGADO", "CANCELADO");

    private final PedidoRepository pedidoRepository;
    private final ProductoRepository productoRepository;

    public PedidoService(PedidoRepository pedidoRepository, ProductoRepository productoRepository) {
        this.pedidoRepository = pedidoRepository;
        this.productoRepository = productoRepository;
    }

    public List<Pedido> obtenerTodos() {
        return pedidoRepository.findAllConDetallesOrderByFechaPedidoDesc();
    }

    public List<Pedido> obtenerPendientes() {
        return pedidoRepository.findByEstadoOrderByFechaPedidoDesc("PENDIENTE");
    }

    public Optional<Pedido> obtenerPorId(Long idPedido) {
        return pedidoRepository.findById(idPedido);
    }

    public Pedido crearPedido(String nombreCliente,
                             String telefono,
                             String correo,
                             Map<Long, Integer> items,
                             String comprobanteUrl,
                             Cliente cliente) {
        if (nombreCliente == null || nombreCliente.isBlank()) {
            throw new IllegalArgumentException("Debes indicar el nombre del cliente");
        }
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("El carrito está vacío");
        }

        Pedido pedido = new Pedido();
        pedido.setCliente(cliente);
        pedido.setNombreCliente(nombreCliente.trim());
        pedido.setTelefono(telefono);
        pedido.setCorreo(correo);
        pedido.setMetodoPago("transferencia");
        pedido.setEstado("PENDIENTE");
        pedido.setComprobanteUrl(comprobanteUrl);

        BigDecimal total = BigDecimal.ZERO;
        for (Map.Entry<Long, Integer> entry : items.entrySet()) {
            Long idProducto = entry.getKey();
            Integer cantidad = entry.getValue();
            if (idProducto == null || cantidad == null || cantidad <= 0) {
                continue;
            }

            Producto producto = productoRepository.findById(idProducto)
                    .orElseThrow(() -> new IllegalArgumentException("Uno de los productos ya no existe"));
            if (!Boolean.TRUE.equals(producto.getActivo())) {
                throw new IllegalArgumentException("El producto " + producto.getNombre() + " no está disponible");
            }
            int stockActual = producto.getStock() == null ? 0 : producto.getStock();
            if (stockActual < cantidad) {
                throw new IllegalArgumentException("No hay stock suficiente de " + producto.getNombre());
            }

            BigDecimal subtotal = producto.getPrecio().multiply(BigDecimal.valueOf(cantidad));
            PedidoDetalle detalle = new PedidoDetalle();
            detalle.setProducto(producto);
            detalle.setCantidad(cantidad);
            detalle.setPrecioUnitario(producto.getPrecio());
            detalle.setSubtotal(subtotal);
            pedido.addDetalle(detalle);
            total = total.add(subtotal);
        }

        if (pedido.getDetalles().isEmpty()) {
            throw new IllegalArgumentException("Agrega al menos un producto al pedido");
        }

        pedido.setTotal(total);
        return pedidoRepository.save(pedido);
    }

    public Pedido actualizarEstado(Long idPedido, String nuevoEstado) {
        Pedido pedido = pedidoRepository.findById(idPedido)
                .orElseThrow(() -> new IllegalArgumentException("El pedido no existe"));

        String estadoNormalizado = nuevoEstado == null ? "" : nuevoEstado.trim().toUpperCase();
        if (!ESTADOS_VALIDOS.contains(estadoNormalizado)) {
            throw new IllegalArgumentException("Estado de pedido no válido");
        }

        if ("PAGADO".equals(estadoNormalizado) && !"PAGADO".equalsIgnoreCase(pedido.getEstado())) {
            for (PedidoDetalle detalle : pedido.getDetalles()) {
                Producto producto = detalle.getProducto();
                if (producto == null || detalle.getCantidad() == null) {
                    continue;
                }
                int stockActual = producto.getStock() == null ? 0 : producto.getStock();
                if (stockActual < detalle.getCantidad()) {
                    throw new IllegalArgumentException("No hay stock suficiente para confirmar " + producto.getNombre());
                }
                producto.setStock(stockActual - detalle.getCantidad());
                productoRepository.save(producto);
            }
        }

        pedido.setEstado(estadoNormalizado);
        return pedidoRepository.save(pedido);
    }

    public Map<Long, Integer> limpiarCarrito(Map<Long, Integer> carrito) {
        if (carrito == null) {
            return new HashMap<>();
        }
        Map<Long, Integer> limpio = new HashMap<>();
        carrito.forEach((id, cantidad) -> {
            if (id != null && cantidad != null && cantidad > 0) {
                limpio.put(id, cantidad);
            }
        });
        return limpio;
    }
}
