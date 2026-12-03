
package com.barbercita.controller;

import com.barbercita.repository.ServicioRepository;
import com.barbercita.service.BarberoService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/barbero")
public class BarberoAdminController {

    private final BarberoService barberoService;
    private final ServicioRepository servicioRepository;

    @GetMapping("/listado")
    public String listado(Model model) {

        model.addAttribute("barberos", barberoService.listar());
        model.addAttribute("servicios", servicioRepository.findByActivoTrue());

        return "admin/barbero/listado";
    }

    @PostMapping("/guardar")
    public String guardar(
            @RequestParam(required = false) Integer idBarbero,
            @RequestParam String nombre,
            @RequestParam String correo,
            @RequestParam(required = false) String telefono,
            @RequestParam(required = false) String especialidad,
            @RequestParam(required = false) String password,
            @RequestParam(required = false) List<Integer> serviciosSeleccionados,
            RedirectAttributes redirectAttributes) {

        try {
            barberoService.guardar(
                    idBarbero,
                    nombre,
                    correo,
                    telefono,
                    especialidad,
                    password,
                    serviciosSeleccionados
            );

            redirectAttributes.addFlashAttribute(
                    "todoOk", "Barbero guardado correctamente.");

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/admin/barbero/listado";
    }

    @PostMapping("/desactivar")
    public String desactivar(
            @RequestParam Integer idBarbero,
            RedirectAttributes redirectAttributes) {

        try {
            barberoService.cambiarEstado(idBarbero, false);

            redirectAttributes.addFlashAttribute(
                    "todoOk", "Barbero desactivado correctamente.");

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/admin/barbero/listado";
    }

    @PostMapping("/activar")
    public String activar(
            @RequestParam Integer idBarbero,
            RedirectAttributes redirectAttributes) {

        try {
            barberoService.cambiarEstado(idBarbero, true);

            redirectAttributes.addFlashAttribute(
                    "todoOk", "Barbero activado correctamente.");

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/admin/barbero/listado";
    }
}
