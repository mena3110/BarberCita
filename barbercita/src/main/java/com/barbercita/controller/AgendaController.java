package com.barbercita.controller;

import com.barbercita.domain.Cita;
import com.barbercita.repository.BarberoRepository;
import com.barbercita.service.AgendaService;
import java.security.Principal;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
@RequestMapping("/agenda")
public class AgendaController {

    private final AgendaService agendaService;
    private final BarberoRepository barberoRepository;

@GetMapping("/barbero")
    public String agendaBarbero(
            @RequestParam(required = false) String fecha,
            Principal principal,
            Model model) {

        LocalDate fechaConsulta;

        if (fecha != null && !fecha.isBlank()) {
            fechaConsulta = LocalDate.parse(fecha);
        } else {
            fechaConsulta = LocalDate.now();
        }

        String correo = principal.getName();

        model.addAttribute(
                "citas",
                agendaService.getAgendaDia(
                        correo,
                        fechaConsulta));

        model.addAttribute(
                "proximaCita",
                agendaService.getProximaCita(correo));

        model.addAttribute(
                "fechaSeleccionada",
                fechaConsulta);

        return "barbero/agenda/listado";
    }

    // El barbero solo puede cambiar el estado de SUS citas
    @PostMapping("/cita/actualizarEstado")
    public String actualizarEstado(
            @RequestParam Integer idCita,
            @RequestParam String estado,
            Principal principal) {

        agendaService.actualizarEstadoBarbero(idCita, estado, principal.getName());

        return "redirect:/agenda/barbero";
    }

    // El admin cambia el estado desde la agenda general (ruta /agenda/general/** = ADMIN)
    @PostMapping("/general/actualizarEstado")
    public String actualizarEstadoAdmin(
            @RequestParam Integer idCita,
            @RequestParam String estado) {

        agendaService.actualizarEstado(idCita, estado);

        return "redirect:/agenda/general";
    }
    
    
    // Método para la agenda general del Admin
    
@GetMapping("/general")
public String agendaGeneral(
        @RequestParam(required = false) Integer idBarbero,
        @RequestParam(required = false) String fecha,
        Model model) {

    LocalDate fechaConsulta = null;

    if (fecha != null && !fecha.isBlank()) {
        fechaConsulta = LocalDate.parse(fecha);
    }

    List<Cita> citas = agendaService.getAgendaGeneral(
            idBarbero,
            fechaConsulta);

    long pendientes = citas.stream()
            .filter(c -> "Pendiente".equalsIgnoreCase(c.getEstado()))
            .count();

    long atendidas = citas.stream()
            .filter(c -> "Atendida".equalsIgnoreCase(c.getEstado()))
            .count();

    long canceladas = citas.stream()
            .filter(c -> "Cancelada".equalsIgnoreCase(c.getEstado()))
            .count();

    model.addAttribute("citas", citas);
    model.addAttribute("totalCitas", citas.size());
    model.addAttribute("pendientes", pendientes);
    model.addAttribute("atendidas", atendidas);
    model.addAttribute("canceladas", canceladas);

    model.addAttribute("barberos",
            barberoRepository.findAll());

    model.addAttribute("fechaSeleccionada", fecha);
    model.addAttribute("barberoSeleccionado", idBarbero);

    return "admin/agenda/listado";
}
}
