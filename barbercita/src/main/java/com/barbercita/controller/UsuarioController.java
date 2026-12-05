package com.barbercita.controller;

import com.barbercita.domain.Usuario;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import com.barbercita.service.UsuarioService;
import org.springframework.security.core.Authentication;
import java.io.IOException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/perfil")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;

    @GetMapping
    public String mostrarPerfil(
            Authentication authentication,
            Model model) {

        Usuario usuario =
                usuarioService.obtenerPorCorreo(
                        authentication.getName());

        model.addAttribute("usuario", usuario);

       return "perfil/perfil";
    }

    @PostMapping("/actualizar")
    public String actualizarPerfil(
            @RequestParam String nombre,
            @RequestParam String telefono,
            @RequestParam(required = false)
            MultipartFile imagenFile,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {

            usuarioService.actualizarPerfil(
                    authentication.getName(),
                    nombre,
                    telefono,
                    imagenFile);

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Perfil actualizado correctamente.");

        } catch (IOException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "Error al actualizar la foto.");
        }

        return "redirect:/perfil";
    }
}