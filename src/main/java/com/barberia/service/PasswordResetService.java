package com.barberia.service;

import com.barberia.entity.PasswordResetToken;
import com.barberia.entity.Usuario;
import com.barberia.repository.PasswordResetTokenRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class PasswordResetService {

    private static final Logger log = LoggerFactory.getLogger(PasswordResetService.class);
    private static final int HORAS_VIGENCIA = 1;

    private final PasswordResetTokenRepository tokenRepository;
    private final UsuarioService usuarioService;

    @Autowired(required = false)
    private JavaMailSender mailSender;

    @Value("${app.base-url:http://localhost:8081}")
    private String baseUrl;

    @Value("${spring.mail.username:}")
    private String mailFrom;

    public PasswordResetService(PasswordResetTokenRepository tokenRepository, UsuarioService usuarioService) {
        this.tokenRepository = tokenRepository;
        this.usuarioService = usuarioService;
    }

    public record ResultadoSolicitud(String token, String correo, boolean emailEnviado) {}

    /**
     * Genera token de recuperación.
     * @return vacío si el correo no existe (no se revela al usuario)
     */
    public Optional<ResultadoSolicitud> solicitarRecuperacion(String correo) {
        if (correo == null || correo.isBlank()) {
            throw new IllegalArgumentException("Debes indicar un correo");
        }

        String correoLimpio = correo.trim();
        Optional<Usuario> usuarioOpt = usuarioService.obtenerPorCorreo(correoLimpio);
        if (usuarioOpt.isEmpty() || !Boolean.TRUE.equals(usuarioOpt.get().getActivo())) {
            log.info("Solicitud de recuperación para correo no registrado o inactivo: {}", correoLimpio);
            return Optional.empty();
        }

        Usuario usuario = usuarioOpt.get();
        tokenRepository.invalidarTokensActivosDeUsuario(usuario.getIdUsuario());

        PasswordResetToken resetToken = new PasswordResetToken();
        resetToken.setUsuario(usuario);
        resetToken.setToken(UUID.randomUUID().toString().replace("-", ""));
        resetToken.setExpiraEn(LocalDateTime.now().plusHours(HORAS_VIGENCIA));
        resetToken.setUsado(false);
        tokenRepository.saveAndFlush(resetToken);

        String linkAbsoluto = baseUrl.replaceAll("/$", "") + "/restablecer-password.html?token=" + resetToken.getToken();
        boolean enviado = enviarCorreo(usuario.getCorreo(), linkAbsoluto);
        log.info("Token de recuperación generado para usuario {} (emailEnviado={}). Token={}",
                usuario.getIdUsuario(), enviado, resetToken.getToken());

        return Optional.of(new ResultadoSolicitud(resetToken.getToken(), usuario.getCorreo(), enviado));
    }

    public PasswordResetToken validarToken(String token) {
        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException("El enlace de recuperación no es válido");
        }

        PasswordResetToken resetToken = tokenRepository.findByToken(token.trim())
                .orElseThrow(() -> new IllegalArgumentException("El enlace de recuperación no es válido o ya no existe"));

        if (!resetToken.estaVigente()) {
            throw new IllegalArgumentException("El enlace ya expiró o ya fue usado. Solicita uno nuevo.");
        }
        return resetToken;
    }

    public void restablecerPassword(String token, String nuevaPassword, String confirmacion) {
        if (nuevaPassword == null || nuevaPassword.length() < 6) {
            throw new IllegalArgumentException("La contraseña debe tener al menos 6 caracteres");
        }
        if (!nuevaPassword.equals(confirmacion)) {
            throw new IllegalArgumentException("Las contraseñas no coinciden");
        }

        PasswordResetToken resetToken = validarToken(token);
        Usuario usuario = resetToken.getUsuario();
        usuario.setPasswordHash(nuevaPassword);
        usuarioService.guardar(usuario);

        resetToken.setUsado(true);
        tokenRepository.save(resetToken);
        tokenRepository.invalidarTokensActivosDeUsuario(usuario.getIdUsuario());
    }

    private boolean enviarCorreo(String destino, String link) {
        if (mailSender == null || mailFrom == null || mailFrom.isBlank()) {
            return false;
        }
        try {
            SimpleMailMessage mensaje = new SimpleMailMessage();
            mensaje.setFrom(mailFrom);
            mensaje.setTo(destino);
            mensaje.setSubject("Barbería El KB - Recuperar contraseña");
            mensaje.setText("""
                    Hola,

                    Recibimos una solicitud para restablecer tu contraseña.
                    Usa este enlace (válido por 1 hora):

                    %s

                    Si no pediste este cambio, ignora este mensaje.

                    Barbería El KB
                    """.formatted(link));
            mailSender.send(mensaje);
            return true;
        } catch (Exception ex) {
            log.warn("No se pudo enviar el correo de recuperación a {}: {}", destino, ex.getMessage());
            return false;
        }
    }
}
