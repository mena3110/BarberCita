/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.barbercita.service;

/**
 *
 * @author MSI
 */

import com.barbercita.domain.Ruta;
import com.barbercita.repository.RutaRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

//rutas de la tabla ruta para que SecurityConfig arme los permisos
@Service
@RequiredArgsConstructor
public class RutaService {

    private final RutaRepository rutaRepository;

    @Transactional(readOnly = true)
    public List<Ruta> getRutas() {
        return rutaRepository.findAllByOrderByRequiereRolAsc();
    }
}
