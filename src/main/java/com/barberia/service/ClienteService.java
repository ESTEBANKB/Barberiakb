package com.barberia.service;

import com.barberia.entity.Cliente;
import com.barberia.entity.Rol;
import com.barberia.entity.Usuario;
import com.barberia.repository.ClienteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class ClienteService {

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private RolService rolService;

    public List<Cliente> obtenerTodos() {
        return clienteRepository.findAll();
    }

    public Optional<Cliente> obtenerPorId(Long id) {
        return clienteRepository.findById(id);
    }

    public Optional<Cliente> obtenerPorCorreo(String correo) {
        return clienteRepository.findByCorreo(correo);
    }

    public Optional<Cliente> obtenerPorDocumento(String documento) {
        return clienteRepository.findByDocumento(documento);
    }

    public Optional<Cliente> obtenerPorUsuarioId(Long idUsuario) {
        return clienteRepository.findByUsuarioIdUsuario(idUsuario);
    }

    public List<Cliente> buscarPorTexto(String texto) {
        if (texto == null || texto.isBlank()) {
            return obtenerTodos();
        }
        String filtro = texto.trim().toLowerCase();
        return obtenerTodos().stream()
                .filter(cliente ->
                        (cliente.getNombres() != null && cliente.getNombres().toLowerCase().contains(filtro))
                                || (cliente.getApellidos() != null && cliente.getApellidos().toLowerCase().contains(filtro))
                                || (cliente.getDocumento() != null && cliente.getDocumento().toLowerCase().contains(filtro))
                                || (cliente.getTelefono() != null && cliente.getTelefono().toLowerCase().contains(filtro))
                                || (cliente.getCorreo() != null && cliente.getCorreo().toLowerCase().contains(filtro)))
                .collect(Collectors.toList());
    }

    public Cliente guardar(Cliente cliente) {
        return clienteRepository.save(cliente);
    }

    /**
     * Registro público: crea Usuario con rol CLIENTE + perfil Cliente (1:1).
     * Separado del CRUD de administración / personal.
     */
    public Cliente registrarClientePublico(String nombres,
                                           String apellidos,
                                           String correo,
                                           String documento,
                                           String telefono,
                                           String password,
                                           String confirmPassword) {
        String nombresN = normalizar(nombres);
        String apellidosN = normalizar(apellidos);
        String correoN = normalizar(correo);
        String documentoN = normalizar(documento);
        String telefonoN = telefono != null ? telefono.trim() : null;

        if (nombresN == null || apellidosN == null || correoN == null || documentoN == null) {
            throw new IllegalArgumentException("Completa todos los campos obligatorios");
        }
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("La contraseña es obligatoria");
        }
        if (!password.equals(confirmPassword)) {
            throw new IllegalArgumentException("Las contraseñas no coinciden");
        }
        if (usuarioService.obtenerPorCorreo(correoN).isPresent()) {
            throw new IllegalArgumentException("El correo ya está registrado");
        }
        if (usuarioService.obtenerPorDocumento(documentoN).isPresent()) {
            throw new IllegalArgumentException("El documento ya está registrado");
        }

        Rol rolCliente = rolService.obtenerPorCodigo("CLIENTE")
                .orElseThrow(() -> new IllegalStateException("No se encontró el rol CLIENTE"));

        Optional<Cliente> clienteExistente = clienteRepository.findByDocumento(documentoN);
        if (clienteExistente.isPresent() && clienteExistente.get().getUsuario() != null) {
            throw new IllegalArgumentException("Ya existe una cuenta asociada a este documento");
        }

        Optional<Cliente> porCorreo = clienteRepository.findByCorreo(correoN);
        if (porCorreo.isPresent()) {
            Cliente clientePorCorreo = porCorreo.get();
            if (clientePorCorreo.getUsuario() != null) {
                throw new IllegalArgumentException("El correo ya está asociado a otra cuenta");
            }
            if (clienteExistente.isPresent()
                    && !clienteExistente.get().getIdCliente().equals(clientePorCorreo.getIdCliente())) {
                throw new IllegalArgumentException(
                        "El documento y el correo pertenecen a perfiles de cliente distintos; contacta a la barbería");
            }
            if (clienteExistente.isEmpty()) {
                clienteExistente = porCorreo;
            }
        }

        Usuario usuario = new Usuario();
        usuario.setNombres(nombresN);
        usuario.setApellidos(apellidosN);
        usuario.setCorreo(correoN);
        usuario.setDocumento(documentoN);
        usuario.setTelefono(telefonoN);
        usuario.setPasswordHash(password);
        usuario.setActivo(true);
        usuario.setRol(rolCliente);
        usuario = usuarioService.guardar(usuario);

        Cliente cliente = clienteExistente.orElseGet(Cliente::new);
        cliente.setUsuario(usuario);
        cliente.setDocumento(documentoN);
        cliente.setNombres(nombresN);
        cliente.setApellidos(apellidosN);
        cliente.setCorreo(correoN);
        cliente.setTelefono(telefonoN);
        return clienteRepository.save(cliente);
    }

    /**
     * Asegura el perfil Cliente para un usuario ya autenticado (p. ej. citas/dashboard).
     * No es el flujo de registro público.
     */
    public Cliente obtenerOCrearDesdeUsuario(Usuario usuario) {
        Optional<Cliente> porUsuario = clienteRepository.findByUsuarioIdUsuario(usuario.getIdUsuario());
        if (porUsuario.isPresent()) {
            return porUsuario.get();
        }

        if (usuario.getCorreo() != null && !usuario.getCorreo().isBlank()) {
            Optional<Cliente> porCorreo = clienteRepository.findByCorreo(usuario.getCorreo());
            if (porCorreo.isPresent() && porCorreo.get().getUsuario() == null) {
                Cliente cliente = porCorreo.get();
                cliente.setUsuario(usuario);
                return clienteRepository.save(cliente);
            }
        }

        Optional<Cliente> porDocumento = clienteRepository.findByDocumento(usuario.getDocumento());
        if (porDocumento.isPresent() && porDocumento.get().getUsuario() == null) {
            Cliente cliente = porDocumento.get();
            cliente.setUsuario(usuario);
            return clienteRepository.save(cliente);
        }

        Cliente cliente = new Cliente();
        cliente.setUsuario(usuario);
        cliente.setDocumento(usuario.getDocumento());
        cliente.setNombres(usuario.getNombres());
        cliente.setApellidos(usuario.getApellidos());
        cliente.setCorreo(usuario.getCorreo());
        cliente.setTelefono(usuario.getTelefono());
        return clienteRepository.save(cliente);
    }

    public void eliminar(Long id) {
        clienteRepository.deleteById(id);
    }

    private String normalizar(String valor) {
        if (valor == null) {
            return null;
        }
        String limpio = valor.trim();
        return limpio.isEmpty() ? null : limpio;
    }
}
