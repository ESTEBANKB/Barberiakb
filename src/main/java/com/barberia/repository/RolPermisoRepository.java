package com.barberia.repository;

import com.barberia.entity.RolPermiso;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;

@Repository
public interface RolPermisoRepository extends JpaRepository<RolPermiso, Long> {

    @EntityGraph(attributePaths = {"permiso", "rol"})
    List<RolPermiso> findByRol_IdRol(Long idRol);

    @Query("""
            SELECT p.codigo FROM RolPermiso rp
            JOIN rp.permiso p
            JOIN rp.rol r
            WHERE r.idRol = :idRol
            """)
    Set<String> findCodigosByRolId(@Param("idRol") Long idRol);

    @Query("""
            SELECT p.codigo FROM RolPermiso rp
            JOIN rp.permiso p
            JOIN rp.rol r
            WHERE UPPER(r.codigo) = UPPER(:codigoRol)
            """)
    Set<String> findCodigosByRolCodigo(@Param("codigoRol") String codigoRol);

    boolean existsByRol_IdRolAndPermiso_Codigo(Long idRol, String codigoPermiso);
}
