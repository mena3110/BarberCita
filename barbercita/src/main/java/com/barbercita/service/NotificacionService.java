/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.barbercita.service;

import com.barbercita.domain.Cita;
import com.barbercita.domain.Notificacion;
import com.barbercita.domain.Usuario;
import com.barbercita.repository.NotificacionRepository;
import jakarta.mail.MessagingException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Service;

//HU-19 y HU-20: arma el correo de la cita, lo envia y lo deja registrado en la tabla notificacion


@Slf4j
@Service
@RequiredArgsConstructor
public class NotificacionService {

    private final CorreoService correoService;
    private final NotificacionRepository notificacionRepository;
    private final MessageSource messageSource;

    @Value("${servidor.http}")
    private String servidor;

    //El tipo puede ser: confirmada, cancelada o recordatorio
    public void avisarCita(Cita cita, String tipo) {
        //Siempre se le avisa al cliente
        enviar(cita.getCliente(), cita, tipo, "correo." + tipo);
        //Al barbero solo se le avisa cuando reservan o cancelan
        if (!tipo.equals("recordatorio")) {
            enviar(cita.getBarbero().getUsuario(), cita, tipo, "correo.barbero." + tipo);
        }
    }

    private void enviar(Usuario usuario, Cita cita, String tipo, String clave) {
        String asunto = getMensaje(clave + ".asunto");
        String texto = String.format(getMensaje(clave + ".texto"),
                usuario.getNombre(),                                                //%1$s
                cita.getServicio().getNombre(),                                     //%2$s
                cita.getBarbero().getUsuario().getNombre(),                         //%3$s
                cita.getFecha().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),  //%4$s
                cita.getHora().format(DateTimeFormatter.ofPattern("HH:mm")),        //%5$s
                String.format("%,.0f", cita.getServicio().getPrecio()),             //%6$s
                cita.getCliente().getNombre(),                                      //%7$s
                servidor + "/cliente/citas",                                        //%8$s
                getMensaje("contacto.direccion"));                                  //%9$s

        Notificacion notificacion = new Notificacion();
        notificacion.setUsuario(usuario);
        notificacion.setCita(cita);
        notificacion.setDescripcion(tipo + " - " + asunto);
        notificacion.setFechaEnvio(LocalDateTime.now());
        try {
            correoService.enviarCorreoHtml(usuario.getCorreo(), asunto, texto);
            notificacion.setEstado("Enviada");
        } catch (MessagingException | MailException e) {
            //Si el correo falla la cita se guarda igual, solo queda registrado como Fallida
            log.warn("No se pudo enviar el correo a " + usuario.getCorreo() + ": " + e.getMessage());
            notificacion.setEstado("Fallida");
        }
        notificacionRepository.save(notificacion);
    }

    private String getMensaje(String clave) {
        return messageSource.getMessage(clave, null, Locale.getDefault());
    }
}