package com.barbercita.service;

import com.barbercita.repository.RolRepository;
import com.barbercita.domain.Barbero;
import com.barbercita.domain.Servicio;
import com.barbercita.domain.Usuario;
import com.barbercita.repository.BarberoRepository;
import com.barbercita.repository.ServicioRepository;
import com.barbercita.repository.UsuarioRepository;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.barbercita.domain.HorarioBarbero;
import com.barbercita.repository.HorarioBarberoRepository;
import java.time.LocalTime;

@Service
@RequiredArgsConstructor
public class BarberoService {

    private final BarberoRepository barberoRepository;
    private final UsuarioRepository usuarioRepository;
    private final ServicioRepository servicioRepository;
    private final PasswordEncoder passwordEncoder;
    private final RolRepository rolRepository;
    private final HorarioBarberoRepository horarioBarberoRepository;

    @Transactional(readOnly = true)
    public List<Barbero> listar() {
        return barberoRepository.findAll();
    }

    @Transactional
    public void guardar(
            Integer idBarbero,
            String nombre,
            String correo,
            String telefono,
            String especialidad,
            String password,
            List<Integer> idsServicios) {

        boolean nuevo = idBarbero == null;

        Usuario usuario;

        if (nuevo) {
            if (usuarioRepository.findByCorreo(correo).isPresent()) {
                throw new IllegalArgumentException(
                        "El correo ya está registrado.");
            }

            if (password == null || password.length() < 8) {
                throw new IllegalArgumentException(
                        "La contraseña debe tener al menos 8 caracteres.");
            }

            usuario = new Usuario();
            usuario.setActivo(true);
            //usuario.setRol("BARBERO");
            usuario.setRol(rolRepository.findByRol("BARBERO").orElseThrow());
            usuario.setPassword(passwordEncoder.encode(password));

        } else {
            Barbero existente = barberoRepository.findById(idBarbero)
                    .orElseThrow(() -> new IllegalArgumentException(
                            "El barbero no existe."));

            usuario = existente.getUsuario();

            usuarioRepository.findByCorreo(correo)
                    .filter(u -> !u.getIdUsuario().equals(usuario.getIdUsuario()))
                    .ifPresent(u -> {
                        throw new IllegalArgumentException(
                                "El correo ya está registrado.");
                    });

            if (password != null && !password.isBlank()) {
                if (password.length() < 8) {
                    throw new IllegalArgumentException(
                            "La contraseña debe tener al menos 8 caracteres.");
                }
                usuario.setPassword(passwordEncoder.encode(password));
            }
        }

        usuario.setNombre(nombre.trim());
        usuario.setCorreo(correo.trim().toLowerCase());
        usuario.setTelefono(telefono);
        //usuario.setRol("BARBERO");
        usuario.setRol(rolRepository.findByRol("BARBERO").orElseThrow());

        usuarioRepository.save(usuario);

        Barbero barbero = nuevo
                ? new Barbero()
                : barberoRepository.findById(idBarbero).orElseThrow();

        barbero.setUsuario(usuario);
        barbero.setEspecialidad(especialidad);

        if (nuevo) {
            barbero.setActivo(true);
        }

        List<Servicio> servicios = new ArrayList<>();

        if (idsServicios != null) {
            for (Integer id : idsServicios) {
                Servicio servicio = servicioRepository.findById(id)
                        .orElseThrow(() -> new IllegalArgumentException(
                                "Uno de los servicios seleccionados no existe."));
                if (!servicio.isActivo()) {
                    throw new IllegalArgumentException(
                            "No se puede asignar un servicio inactivo.");
                }
                servicios.add(servicio);
            }
        }

                barbero.setServicios(servicios);
        barberoRepository.save(barbero);

        // Un barbero nuevo empieza con horario de lunes (1) a sabado (6), de 8:00 a 17:00
        if (nuevo) {
            for (int dia = 1; dia <= 6; dia++) {
                HorarioBarbero horario = new HorarioBarbero();
                horario.setBarbero(barbero);
                horario.setDiaSemana(dia);
                horario.setHoraInicio(LocalTime.of(8, 0));
                horario.setHoraFin(LocalTime.of(17, 0));
                horarioBarberoRepository.save(horario);
            }
        }
    }

    @Transactional
    public void cambiarEstado(Integer idBarbero, boolean activo) {
        Barbero barbero = barberoRepository.findById(idBarbero)
                .orElseThrow(() -> new IllegalArgumentException(
                        "El barbero no existe."));

        barbero.setActivo(activo);
        barbero.getUsuario().setActivo(activo);

        usuarioRepository.save(barbero.getUsuario());
        barberoRepository.save(barbero);
    }
}
