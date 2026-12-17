/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.barbercita.service;

import com.barbercita.domain.TokenRecuperacion;
import com.barbercita.domain.Usuario;
import com.barbercita.repository.TokenRecuperacionRepository;
import com.barbercita.repository.UsuarioRepository;
import jakarta.mail.MessagingException;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.mail.MailException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 *
 * @author Valeria
 */
//HU-04: recuperar la contrasena con un enlace temporal que se envia por correo
@Slf4j
@Service
@RequiredArgsConstructor
public class RecuperarService {

    //Minutos que dura el enlace antes de vencer
    private static final int MINUTOS_VALIDO = 30;

    private final UsuarioRepository usuarioRepository;
    private final TokenRecuperacionRepository tokenRepository;
    private final CorreoService correoService;
    private final PasswordEncoder passwordEncoder;
    private final MessageSource messageSource;

    @Value("${servidor.http}")
    private String servidor;

    //Crea el token y envia el enlace al correo del usuario
    @Transactional
    public void enviarEnlace(String correo) {
        Optional<Usuario> usuario = usuarioRepository.findByCorreo(correo);
        //Si el correo no existe o esta inactivo no se dice nada en pantalla,
        //asi nadie puede averiguar que correos estan registrados
        if (usuario.isEmpty() || !usuario.get().isActivo()) {
            log.info("Se pidio recuperar la contrasena de un correo no valido: " + correo);
            return;
        }

        TokenRecuperacion token = new TokenRecuperacion();
        token.setUsuario(usuario.get());
        token.setToken(UUID.randomUUID().toString());
        token.setEstado("Activo");
        token.setFecha(LocalDateTime.now().plusMinutes(MINUTOS_VALIDO));
        tokenRepository.save(token);

        String asunto = getMensaje("correo.recuperar.asunto");
        String texto = String.format(getMensaje("correo.recuperar.texto"),
                usuario.get().getNombre(),                                      //%1$s
                servidor + "/recuperar/nueva?token=" + token.getToken(),        //%2$s
                MINUTOS_VALIDO);                                                //%3$s
        try {
            correoService.enviarCorreoHtml(correo, asunto, texto);
            log.info("Se envio el enlace para recuperar la contrasena a " + correo);
        } catch (MessagingException | MailException e) {
            log.warn("No se pudo enviar el correo a " + correo + ": " + e.getMessage());
            throw new IllegalStateException("No se pudo enviar el correo");
        }
    }

    //Devuelve el token solo si existe, esta Activo y todavia no vencio
    @Transactional(readOnly = true)
    public Optional<TokenRecuperacion> getTokenValido(String token) {
        Optional<TokenRecuperacion> encontrado = tokenRepository.findByToken(token);
        if (encontrado.isPresent()
                && encontrado.get().getEstado().equals("Activo")
                && encontrado.get().getFecha().isAfter(LocalDateTime.now())) {
            return encontrado;
        }
        return Optional.empty();
    }

    //La contrasena debe tener minimo 8 caracteres, una mayuscula y un numero
    public boolean esPasswordValida(String password) {
        return password != null
                && password.length() >= 8
                && password.matches(".*[A-Z].*")
                && password.matches(".*[0-9].*");
    }

    //Guarda la contrasena nueva encriptada y el token queda Usado para que no sirva otra vez
    @Transactional
    public void cambiarPassword(String token, String password) {
        Optional<TokenRecuperacion> valido = getTokenValido(token);
        if (valido.isEmpty()) {
            throw new IllegalArgumentException("El enlace no es valido o ya vencio");
        }
        Usuario usuario = valido.get().getUsuario();
        usuario.setPassword(passwordEncoder.encode(password));
        usuarioRepository.save(usuario);

        valido.get().setEstado("Usado");
        tokenRepository.save(valido.get());
        log.info("El usuario " + usuario.getCorreo() + " cambio su contrasena");
    }

    private String getMensaje(String clave) {
        return messageSource.getMessage(clave, null, Locale.getDefault());
    }
}