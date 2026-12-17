/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.barbercita.controller;

/**
 *
 * @author MSI
 */

import com.barbercita.domain.Pago;
import com.barbercita.service.BarberoService;
import com.barbercita.service.PagoService;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

// HU-18 - reporte de ingresos del administrador (dentro de la seccion Reportes)
@Controller
@RequiredArgsConstructor
@RequestMapping("/reportes/ingresos")
public class IngresoController {

    // Se comunica con la capa de servicio
    private final PagoService pagoService;
    private final BarberoService barberoService;
    private final MessageSource messageSource;

    // Muestra los pagos de un periodo y por barbero.
    // Si no se escogen fechas se usa desde el primer dia del mes hasta hoy.
    @GetMapping
    public String listado(@RequestParam(required = false) String fechaInicio,
            @RequestParam(required = false) String fechaFin,
            @RequestParam(required = false) Integer idBarbero,
            Model model) {

        LocalDate inicio = LocalDate.now().withDayOfMonth(1);
        LocalDate fin = LocalDate.now();
        if (fechaInicio != null && !fechaInicio.isBlank()) {
            inicio = LocalDate.parse(fechaInicio);
        }
        if (fechaFin != null && !fechaFin.isBlank()) {
            fin = LocalDate.parse(fechaFin);
        }

        // Si el rango esta al reves no se consulta y se muestra el mensaje
        List<Pago> pagos = List.of();
        if (inicio.isAfter(fin)) {
            model.addAttribute("error", messageSource.getMessage("ingresos.error01", null, Locale.getDefault()));
        } else {
            pagos = pagoService.getPagosPeriodo(inicio, fin, idBarbero);
        }

        model.addAttribute("pagos", pagos);
        model.addAttribute("totalPagos", pagos.size());
        model.addAttribute("totalCobrado", pagoService.calcularTotal(pagos));
        model.addAttribute("totalesMetodo", pagoService.getTotalesPorMetodo(pagos));
        model.addAttribute("barberos", barberoService.listar());
        // Se devuelven los filtros para que el formulario conserve lo que escogio el usuario
        model.addAttribute("fechaInicio", inicio);
        model.addAttribute("fechaFin", fin);
        model.addAttribute("idBarbero", idBarbero);
        return "admin/ingreso/listado";
    }
}
