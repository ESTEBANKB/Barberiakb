package com.barberia.controller;

import com.barberia.dto.AbrirConversacionRequest;
import com.barberia.dto.ConversacionDto;
import com.barberia.dto.EnviarMensajeRequest;
import com.barberia.dto.MensajeDto;
import com.barberia.entity.Usuario;
import com.barberia.service.ChatService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    @Autowired
    private ChatService chatService;

    @GetMapping("/conversaciones")
    public ResponseEntity<?> listarConversaciones(HttpSession session) {
        Usuario usuario = usuarioSesion(session);
        if (usuario == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Debes iniciar sesión"));
        }
        return ResponseEntity.ok(chatService.listarConversaciones(usuario));
    }

    @PostMapping("/conversaciones")
    public ResponseEntity<?> abrirConversacion(@RequestBody AbrirConversacionRequest request,
                                               HttpSession session) {
        Usuario usuario = usuarioSesion(session);
        if (usuario == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Debes iniciar sesión"));
        }
        ConversacionDto conversacion = chatService.abrirPorCita(request.idCita(), usuario);
        return ResponseEntity.status(HttpStatus.CREATED).body(conversacion);
    }

    @GetMapping("/conversaciones/{id}/mensajes")
    public ResponseEntity<?> listarMensajes(@PathVariable Long id, HttpSession session) {
        Usuario usuario = usuarioSesion(session);
        if (usuario == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Debes iniciar sesión"));
        }
        List<MensajeDto> mensajes = chatService.listarMensajes(id, usuario);
        return ResponseEntity.ok(mensajes);
    }

    @PostMapping("/conversaciones/{id}/mensajes")
    public ResponseEntity<?> enviarMensaje(@PathVariable Long id,
                                           @RequestBody EnviarMensajeRequest request,
                                           HttpSession session) {
        Usuario usuario = usuarioSesion(session);
        if (usuario == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Debes iniciar sesión"));
        }
        MensajeDto mensaje = chatService.enviarMensaje(id, request.cuerpo(), usuario);
        return ResponseEntity.status(HttpStatus.CREATED).body(mensaje);
    }

    private Usuario usuarioSesion(HttpSession session) {
        Object attr = session.getAttribute("usuarioLogueado");
        if (attr instanceof Usuario usuario) {
            return usuario;
        }
        return null;
    }
}
