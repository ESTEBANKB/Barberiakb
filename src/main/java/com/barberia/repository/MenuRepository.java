package com.barberia.repository;

import com.barberia.entity.Menu;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MenuRepository extends JpaRepository<Menu, Long> {

    @Query("""
            select m from MenuRol mr
            join mr.menu m
            join mr.rol r
            where r.codigo = :codigo
              and m.activo = true
              and m.visible = true
              and mr.visible = true
            order by m.orden, m.nombre
            """)
    List<Menu> findVisiblesByRolCodigo(@Param("codigo") String codigo);
}
