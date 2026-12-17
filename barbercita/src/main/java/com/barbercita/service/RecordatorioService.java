/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.barbercita.service;

import com.barbercita.domain.Cita;
import com.barbercita.repository.CitaRepository;
import com.barbercita.repository.NotificacionRepository;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 *
 * @author Valeria
 */

//HU-20: tema investigado 

//Con @Scheduled Spring ejecuta este metodo solo, sin que nadie entre a la pagina, a la hora que diga recordatorio.cron en el application.properties

@Slf4j
@Service
@RequiredArgsConstructor
public class RecordatorioService {

    private final CitaRepository citaRepository;
    private final NotificacionRepository notificacionRepository;
    private final NotificacionService notificacionService;

    @Scheduled(cron = "${recordatorio.cron}")
    @Transactional
    public void enviarRecordatorios() {
        LocalDate manana = LocalDate.now().plusDays(1);
        var citas = citaRepository.findByFechaAndEstado(manana, "Pendiente");
        int enviados = 0;
        for (Cita cita : citas) {
            //Se revisa que no se le haya mandado ya el recordatorio de esta cita
            boolean yaEnviado = notificacionRepository
                    .existsByCitaIdCitaAndEstadoAndDescripcionStartingWith(cita.getIdCita(), "Enviada", "recordatorio");
            if (!yaEnviado) {
                notificacionService.avisarCita(cita, "recordatorio");
                enviados++;
            }
        }
        log.info("Recordatorios para el " + manana + ": " + enviados + " enviados");
    }
}