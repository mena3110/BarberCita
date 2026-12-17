package com.barbercita.service;

import com.barbercita.domain.Cita;
import com.barbercita.repository.CitaRepository;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ReporteService {

    private final CitaRepository citaRepository;

    public long totalCitas(
            LocalDate inicio,
            LocalDate fin) {

        return citaRepository.countByFechaBetween(
                inicio,
                fin);
    }

    public long atendidas(
            LocalDate inicio,
            LocalDate fin) {

        return citaRepository.countByFechaBetweenAndEstado(
                inicio,
                fin,
                "Atendida");
    }

    public long canceladas(
            LocalDate inicio,
            LocalDate fin) {

        return citaRepository.countByFechaBetweenAndEstado(
                inicio,
                fin,
                "Cancelada");
    }

    public long pendientes(
            LocalDate inicio,
            LocalDate fin) {

        return citaRepository.countByFechaBetweenAndEstado(
                inicio,
                fin,
                "Pendiente");
    }

    public List<Object[]> obtenerServiciosMasSolicitados(
            LocalDate inicio,
            LocalDate fin) {

        return citaRepository.obtenerServiciosMasSolicitados(
                inicio,
                fin);
    }

    public List<Object[]> obtenerRendimientoBarberos(
            LocalDate inicio,
            LocalDate fin) {

        return citaRepository.obtenerRendimientoBarberos(
                inicio,
                fin);
    }

    public List<Cita> obtenerCitasPorPeriodo(
            LocalDate inicio,
            LocalDate fin) {

        return citaRepository.findByFechaBetween(
                inicio,
                fin);
    }

}
