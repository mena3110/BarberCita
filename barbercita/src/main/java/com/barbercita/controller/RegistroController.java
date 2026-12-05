
package com.barbercita.controller;

import com.barbercita.domain.Usuario;
import com.barbercita.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class RegistroController {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public RegistroController(UsuarioRepository usuarioRepository,
                              PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/registro")
    public String mostrarRegistro() {
        return "registro";
    }

    @PostMapping("/registro")
    public String registrarCliente(
            @RequestParam String nombre,
            @RequestParam String correo,
            @RequestParam String telefono,
            @RequestParam String password,
            @RequestParam String confirmarPassword,
            Model model,
            RedirectAttributes redirectAttributes) {

        nombre = nombre.trim();
        correo = correo.trim().toLowerCase();
        telefono = telefono.trim();

        if (nombre.isBlank() || correo.isBlank()
                || telefono.isBlank() || password.isBlank()
                || confirmarPassword.isBlank()) {
            model.addAttribute("error", "registro.error.campos");
            return "registro";
        }

        if (nombre.length() > 100) {
            model.addAttribute("error", "registro.error.nombre");
            return "registro";
        }

        if (!correo.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            model.addAttribute("error", "registro.error.correo");
            return "registro";
        }

        if (telefono.length() > 20) {
            model.addAttribute("error", "registro.error.telefono");
            return "registro";
        }

        if (password.length() < 8) {
            model.addAttribute("error", "registro.error.password");
            return "registro";
        }

        if (!password.equals(confirmarPassword)) {
            model.addAttribute("error", "registro.error.confirmacion");
            return "registro";
        }

        if (usuarioRepository.findByCorreo(correo).isPresent()) {
            model.addAttribute("error", "registro.error.duplicado");
            return "registro";
        }

        Usuario usuario = new Usuario();
        usuario.setNombre(nombre);
        usuario.setCorreo(correo);
        usuario.setTelefono(telefono);
        usuario.setPassword(passwordEncoder.encode(password));
        usuario.setRol("CLIENTE");
        usuario.setActivo(true);
        usuario.setFoto(null);

        usuarioRepository.save(usuario);

        redirectAttributes.addFlashAttribute(
                "registroExitoso", "registro.exito"
        );

        return "redirect:/login";
    }
}
