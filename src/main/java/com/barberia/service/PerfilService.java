package com.barberia.service;

import com.barberia.entity.Cliente;
import com.barberia.entity.Usuario;
import com.barberia.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
@Transactional
public class PerfilService {

    private static final Set<String> EXTENSIONES = Set.of("jpg", "jpeg", "png", "webp");
    private static final long MAX_BYTES = 2 * 1024 * 1024;

    private final UsuarioRepository usuarioRepository;
    private final ClienteService clienteService;

    @Value("${app.upload.dir:./uploads/perfiles}")
    private String uploadDir;

    public PerfilService(UsuarioRepository usuarioRepository, ClienteService clienteService) {
        this.usuarioRepository = usuarioRepository;
        this.clienteService = clienteService;
    }

    public Usuario actualizarPerfil(Long idUsuario, String nombres, String apellidos,
                                    String telefono, String notas, MultipartFile foto) {
        Usuario usuario = usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));

        if (nombres == null || nombres.isBlank()) {
            throw new IllegalArgumentException("Los nombres son obligatorios");
        }
        if (apellidos == null || apellidos.isBlank()) {
            throw new IllegalArgumentException("Los apellidos son obligatorios");
        }

        usuario.setNombres(nombres.trim());
        usuario.setApellidos(apellidos.trim());
        usuario.setTelefono(telefono == null || telefono.isBlank() ? null : telefono.trim());
        usuario.setNotas(notas == null || notas.isBlank() ? null : notas.trim());

        if (foto != null && !foto.isEmpty()) {
            usuario.setFotoUrl(guardarFoto(idUsuario, foto));
        }

        Usuario guardado = usuarioRepository.save(usuario);

        if (usuario.getRol() != null && "CLIENTE".equalsIgnoreCase(usuario.getRol().getCodigo())) {
            Cliente cliente = clienteService.obtenerOCrearDesdeUsuario(guardado);
            cliente.setNombres(guardado.getNombres());
            cliente.setApellidos(guardado.getApellidos());
            cliente.setTelefono(guardado.getTelefono());
            cliente.setNotas(guardado.getNotas());
            clienteService.guardar(cliente);
        }

        return guardado;
    }

    private String guardarFoto(Long idUsuario, MultipartFile foto) {
        String original = foto.getOriginalFilename() == null ? "" : foto.getOriginalFilename();
        String ext = extension(original);
        if (!EXTENSIONES.contains(ext)) {
            throw new IllegalArgumentException("La foto debe ser JPG, PNG o WEBP");
        }
        if (foto.getSize() > MAX_BYTES) {
            throw new IllegalArgumentException("La foto no puede superar 2 MB");
        }

        try {
            Path carpeta = Paths.get(uploadDir).toAbsolutePath().normalize();
            Files.createDirectories(carpeta);
            String nombre = "u-" + idUsuario + "-" + UUID.randomUUID().toString().substring(0, 8) + "." + ext;
            Path destino = carpeta.resolve(nombre);
            Files.copy(foto.getInputStream(), destino, StandardCopyOption.REPLACE_EXISTING);
            return "/imagenes/perfiles/" + nombre;
        } catch (IOException ex) {
            throw new IllegalArgumentException("No se pudo guardar la foto: " + ex.getMessage());
        }
    }

    private String extension(String nombre) {
        int i = nombre.lastIndexOf('.');
        if (i < 0) {
            return "";
        }
        return nombre.substring(i + 1).toLowerCase(Locale.ROOT);
    }
}
