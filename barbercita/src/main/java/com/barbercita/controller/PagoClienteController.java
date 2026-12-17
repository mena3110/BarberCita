/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.barbercita.controller;

/**
 *
 * @author MSI
 */
import com.barbercita.service.PagoService;
import java.security.Principal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

// HU-17: el cliente consulta el historial de pagos de sus citas
@Controller
@RequiredArgsConstructor
@RequestMapping("/cliente/pagos")
public class PagoClienteController {

    // Para comunicarse con la capa de servicio
    private final PagoService pagoService;

    // Pantalla de mis pagos - listado de pagos y total pagado
    @GetMapping
    public String listado(Principal principal, Model model) {
        // Se obtiene el correo del usuario que inicio sesion
        var pagos = pagoService.getPagosCliente(principal.getName());
        model.addAttribute("pagos", pagos);
        model.addAttribute("totalPagos", pagos.size());
        model.addAttribute("totalPagado", pagoService.calcularTotal(pagos));
        return "cliente/pago/listado";
    }
}