/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.barbercita.controller;

import com.barbercita.domain.TokenRecuperacion;
import com.barbercita.service.RecuperarService;
import java.util.Locale;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 *
 * @author Valeria
 */
//HU-04: pantallas para recuperar la contrasena

@Controller

@RequiredArgsConstructor
@RequestMapping("/recuperar")
public class RecuperarController {

    private final RecuperarService recuperarService;
    private final MessageSource messageSource;

    //Pantalla para escribir el correo
    @GetMapping
    public String solicitar() {
        return "recuperar/solicitar";
    }

    //Envia el enlace al correo. Siempre se muestra el mismo mensaje, exista o no el correo
    @PostMapping("/enviar")
    public String enviar(@RequestParam String correo, RedirectAttributes redirectAttributes) {
        String titulo = "todoOk";
        String mensaje = "recuperar.enviado";
        try {
            recuperarService.enviarEnlace(correo);
        } catch (IllegalStateException e) {
            titulo = "error";
            mensaje = "recuperar.error04";
        }
        redirectAttributes.addFlashAttribute(titulo, messageSource.getMessage(mensaje, null, Locale.getDefault()));
        return "redirect:/recuperar";
    }

    //Pantalla que se abre desde el enlace del correo
    @GetMapping("/nueva")
    public String nueva(@RequestParam String token, Model model, RedirectAttributes redirectAttributes) {
        Optional<TokenRecuperacion> valido = recuperarService.getTokenValido(token);
        if (valido.isEmpty()) {
            redirectAttributes.addFlashAttribute("error",
                    messageSource.getMessage("recuperar.error01", null, Locale.getDefault()));
            return "redirect:/recuperar";
        }
        model.addAttribute("token", token);
        return "recuperar/nueva";
    }

    //Guarda la contrasena nueva
    @PostMapping("/guardar")
    public String guardar(@RequestParam String token,
            @RequestParam String password,
            @RequestParam String confirmar,
            RedirectAttributes redirectAttributes) {
        //Las dos contrasenas tienen que ser iguales
        if (!password.equals(confirmar)) {
            redirectAttributes.addFlashAttribute("error",
                    messageSource.getMessage("recuperar.error02", null, Locale.getDefault()));
            redirectAttributes.addAttribute("token", token);
            return "redirect:/recuperar/nueva";
        }
        //Tiene que cumplir las reglas: 8 caracteres, una mayuscula y un numero
        if (!recuperarService.esPasswordValida(password)) {
            redirectAttributes.addFlashAttribute("error",
                    messageSource.getMessage("recuperar.error03", null, Locale.getDefault()));
            redirectAttributes.addAttribute("token", token);
            return "redirect:/recuperar/nueva";
        }
        try {
            recuperarService.cambiarPassword(token, password);
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error",
                    messageSource.getMessage("recuperar.error01", null, Locale.getDefault()));
            return "redirect:/recuperar";
        }
        redirectAttributes.addFlashAttribute("todoOk",
                messageSource.getMessage("recuperar.ok", null, Locale.getDefault()));
        return "redirect:/login";
    }
}