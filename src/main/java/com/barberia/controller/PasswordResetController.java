package com.barberia.controller;

import com.barberia.service.PasswordResetService;
import com.barberia.service.PasswordResetService.ResultadoSolicitud;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
public class PasswordResetController {

    private final PasswordResetService passwordResetService;

    public PasswordResetController(PasswordResetService passwordResetService) {
        this.passwordResetService = passwordResetService;
    }

    @GetMapping({"/recuperar-password.html", "/recuperar-password"})
    public String mostrarSolicitud() {
        return "recuperar-password";
    }

    @PostMapping("/recuperar-password")
    public String solicitar(@RequestParam String correo,
                            RedirectAttributes redirectAttributes) {
        try {
            Optional<ResultadoSolicitud> resultado = passwordResetService.solicitarRecuperacion(correo);

            // Sin revelar si el correo existe: si no hay resultado, volvemos con mensaje genérico
            if (resultado.isEmpty()) {
                redirectAttributes.addFlashAttribute("mensaje",
                        "Si el correo está registrado, te preparamos el mensaje de recuperación.");
                return "redirect:/recuperar-password.html";
            }

            ResultadoSolicitud data = resultado.get();
            // Modo sin correo oficial: abrimos bandeja simulada con el token
            if (!data.emailEnviado()) {
                return "redirect:/buzon-recuperacion.html?token=" + data.token()
                        + "&correo=" + java.net.URLEncoder.encode(data.correo(), java.nio.charset.StandardCharsets.UTF_8);
            }

            redirectAttributes.addFlashAttribute("mensaje",
                    "Revisa tu correo: te enviamos el enlace para restablecer la contraseña.");
            return "redirect:/recuperar-password.html";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/recuperar-password.html";
        }
    }

    @GetMapping({"/buzon-recuperacion.html", "/buzon-recuperacion"})
    public String mostrarBuzon(@RequestParam String token,
                               @RequestParam(required = false) String correo,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        try {
            passwordResetService.validarToken(token);
            model.addAttribute("token", token);
            model.addAttribute("correo", correo != null ? correo : "tu correo");
            return "buzon-recuperacion";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/recuperar-password.html";
        }
    }

    @GetMapping({"/restablecer-password.html", "/restablecer-password"})
    public String mostrarRestablecer(@RequestParam(required = false) String token,
                                     Model model,
                                     RedirectAttributes redirectAttributes) {
        try {
            passwordResetService.validarToken(token);
            model.addAttribute("token", token);
            return "restablecer-password";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/recuperar-password.html";
        }
    }

    @PostMapping("/restablecer-password")
    public String restablecer(@RequestParam String token,
                              @RequestParam String password,
                              @RequestParam String confirmPassword,
                              RedirectAttributes redirectAttributes) {
        try {
            passwordResetService.restablecerPassword(token, password, confirmPassword);
            redirectAttributes.addAttribute("mensaje", "Contraseña actualizada. Ya puedes iniciar sesión.");
            return "redirect:/inicio_seccion.html";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/restablecer-password.html?token=" + token;
        }
    }
}
