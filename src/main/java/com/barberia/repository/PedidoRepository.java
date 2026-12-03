package com.barberia.repository;

import com.barberia.entity.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    List<Pedido> findAllByOrderByFechaPedidoDesc();
    List<Pedido> findByEstadoOrderByFechaPedidoDesc(String estado);

    @Query("""
            select distinct p
            from Pedido p
            left join fetch p.detalles d
            left join fetch d.producto
            order by p.fechaPedido desc
            """)
    List<Pedido> findAllConDetallesOrderByFechaPedidoDesc();
}
