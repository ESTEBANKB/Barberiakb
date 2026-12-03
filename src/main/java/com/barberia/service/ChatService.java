package com.barberia.service;

import com.barberia.dto.ConversacionDto;
import com.barberia.dto.MensajeDto;
import com.barberia.entity.*;
import com.barberia.repository.CitaRepository;
import com.barberia.repository.ConversacionRepository;
import com.barberia.repository.MensajeRepository;
import com.barberia.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Comparator;
import java.util.List;

@Service
@Transactional
public class ChatService {

    @Autowired
    private ConversacionRepository conversacionRepository;

    @Autowired
    private MensajeRepository mensajeRepository;

    @Autowired
    private CitaRepository citaRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    public List<ConversacionDto> listarConversaciones(Usuario usuario) {
        return conversacionRepository.findByParticipante(usuario.getIdUsuario()).stream()
                .sorted(Comparator.comparing(Conversacion::getFechaCreacion,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .map(c -> toDto(c, usuario))
                .toList();
    }

    public ConversacionDto abrirPorCita(Long idCita, Usuario usuario) {
        if (idCita == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "idCita es obligatorio");
        }

        Cita cita = citaRepository.findByIdConDetalles(idCita)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cita no encontrada"));

        validarParticipante(cita, usuario);

        Conversacion conversacion = conversacionRepository.findByCitaIdConDetalles(idCita)
                .orElseGet(() -> {
                    Conversacion nueva = new Conversacion();
                    nueva.setCita(cita);
                    return conversacionRepository.save(nueva);
                });

        if (conversacion.getCita().getCliente() == null || conversacion.getCita().getBarbero() == null) {
            conversacion = conversacionRepository.findByIdConDetalles(conversacion.getIdConversacion())
                    .orElse(conversacion);
        }

        return toDto(conversacion, usuario);
    }

    public List<MensajeDto> listarMensajes(Long idConversacion, Usuario usuario) {
        Conversacion conversacion = obtenerConversacionAutorizada(idConversacion, usuario);
        return mensajeRepository.findByConversacionIdOrdenados(conversacion.getIdConversacion()).stream()
                .map(m -> toMensajeDto(m, usuario))
                .toList();
    }

    public MensajeDto enviarMensaje(Long idConversacion, String cuerpo, Usuario usuario) {
        if (cuerpo == null || cuerpo.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El mensaje no puede estar vacío");
        }
        String texto = cuerpo.trim();
        if (texto.length() > 500) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El mensaje supera 500 caracteres");
        }

        Conversacion conversacion = obtenerConversacionAutorizada(idConversacion, usuario);
        Usuario remitente = usuarioRepository.findById(usuario.getIdUsuario())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario no encontrado"));

        Mensaje mensaje = new Mensaje();
        mensaje.setConversacion(conversacion);
        mensaje.setRemitente(remitente);
        mensaje.setCuerpo(texto);
        mensaje.setLeido(false);

        return toMensajeDto(mensajeRepository.save(mensaje), usuario);
    }

    private Conversacion obtenerConversacionAutorizada(Long idConversacion, Usuario usuario) {
        Conversacion conversacion = conversacionRepository.findByIdConDetalles(idConversacion)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Conversación no encontrada"));
        validarParticipante(conversacion.getCita(), usuario);
        return conversacion;
    }

    private void validarParticipante(Cita cita, Usuario usuario) {
        Long userId = usuario.getIdUsuario();
        boolean esBarbero = cita.getBarbero() != null
                && userId.equals(cita.getBarbero().getIdUsuario());

        boolean esCliente = false;
        Cliente cliente = cita.getCliente();
        if (cliente != null) {
            if (cliente.getUsuario() != null && userId.equals(cliente.getUsuario().getIdUsuario())) {
                esCliente = true;
            } else if (usuario.getCorreo() != null && usuario.getCorreo().equalsIgnoreCase(cliente.getCorreo())) {
                esCliente = true;
            } else if (usuario.getDocumento() != null && usuario.getDocumento().equals(cliente.getDocumento())) {
                esCliente = true;
            }
        }

        if (!esBarbero && !esCliente) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No eres participante de esta cita");
        }
    }

    private ConversacionDto toDto(Conversacion conversacion, Usuario usuario) {
        Cita cita = conversacion.getCita();
        String nombreOtro;
        if (cita.getBarbero() != null && usuario.getIdUsuario().equals(cita.getBarbero().getIdUsuario())) {
            Cliente cliente = cita.getCliente();
            nombreOtro = cliente != null
                    ? (cliente.getNombres() + " " + cliente.getApellidos()).trim()
                    : "Cliente";
        } else {
            Usuario barbero = cita.getBarbero();
            nombreOtro = barbero != null
                    ? (barbero.getNombres() + " " + barbero.getApellidos()).trim()
                    : "Barbero";
        }

        return new ConversacionDto(
                conversacion.getIdConversacion(),
                cita.getIdCita(),
                cita.getFechaHora(),
                cita.getEstado(),
                cita.getServicio() != null ? cita.getServicio().getNombre() : "",
                nombreOtro,
                conversacion.getFechaCreacion()
        );
    }

    private MensajeDto toMensajeDto(Mensaje mensaje, Usuario usuario) {
        Usuario remitente = mensaje.getRemitente();
        String nombre = remitente != null
                ? (remitente.getNombres() + " " + remitente.getApellidos()).trim()
                : "Usuario";
        Long idRemitente = remitente != null ? remitente.getIdUsuario() : null;
        boolean mio = idRemitente != null && idRemitente.equals(usuario.getIdUsuario());

        return new MensajeDto(
                mensaje.getIdMensaje(),
                idRemitente,
                nombre,
                mensaje.getCuerpo(),
                mensaje.getFechaEnvio(),
                mio
        );
    }
}
