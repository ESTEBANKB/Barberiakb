package com.barberia.service;

import com.barberia.entity.Usuario;
import com.barberia.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<Usuario> obtenerTodos() {
        return usuarioRepository.findAll();
    }

    public Optional<Usuario> obtenerPorId(Long id) {
        return usuarioRepository.findById(id);
    }

    public Optional<Usuario> obtenerPorCorreo(String correo) {
        return usuarioRepository.findByCorreo(correo);
    }

    public Optional<Usuario> obtenerPorDocumento(String documento) {
        return usuarioRepository.findByDocumento(documento);
    }

    public List<Usuario> obtenerBarberosActivos() {
        return usuarioRepository.findByRol_CodigoAndActivoTrue("BARBERO");
    }

    public boolean claveValida(Usuario usuario, String password) {
        String hash = usuario.getPasswordHash();
        if (hash == null || password == null) {
            return false;
        }
        if (esBcrypt(hash)) {
            return passwordEncoder.matches(password, hash);
        }
        return password.equals(hash);
    }

    public void actualizarHashSiEsPlano(Usuario usuario, String passwordPlano) {
        if (!esBcrypt(usuario.getPasswordHash())) {
            usuario.setPasswordHash(passwordEncoder.encode(passwordPlano));
            usuarioRepository.save(usuario);
        }
    }

    public Usuario guardar(Usuario usuario) {
        String hash = usuario.getPasswordHash();
        if (hash != null && !hash.isBlank() && !esBcrypt(hash)) {
            usuario.setPasswordHash(passwordEncoder.encode(hash));
        }
        return usuarioRepository.save(usuario);
    }

    public void eliminar(Long id) {
        usuarioRepository.deleteById(id);
    }

    private boolean esBcrypt(String valor) {
        return valor != null && (valor.startsWith("$2a$") || valor.startsWith("$2b$") || valor.startsWith("$2y$"));
    }
}
