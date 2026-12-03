package com.barberia.repository;

import com.barberia.entity.Usuario;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    @EntityGraph(attributePaths = "rol")
    Optional<Usuario> findByCorreo(String correo);

    @EntityGraph(attributePaths = "rol")
    Optional<Usuario> findByDocumento(String documento);

    @EntityGraph(attributePaths = "rol")
    List<Usuario> findAll();

    @EntityGraph(attributePaths = "rol")
    Optional<Usuario> findById(Long id);

    @EntityGraph(attributePaths = "rol")
    List<Usuario> findByRol_CodigoAndActivoTrue(String codigo);
}

