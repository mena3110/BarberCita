package com.barbercita.repository;

import com.barbercita.domain.Cita;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

@Repository
public interface CitaRepository extends JpaRepository<Cita, Integer> {

    //Citas de un barbero en una fecha que no esten en el estado indicado (por ejemplo, Cancelada)
    public List<Cita> findByBarberoIdBarberoAndFechaAndEstadoNot(Integer idBarbero, LocalDate fecha, String estado);

    // Para encontrar citas de un cliente en un estado desde una fecha, ordenadas por fecha y hora (HU-08)
    public List<Cita> findByClienteCorreoAndEstadoAndFechaGreaterThanEqualOrderByFechaAscHoraAsc(String correo, String estado, LocalDate fecha);

    // Para encontrar todas las citas de un cliente, de la mas reciente a la mas antigua
    public List<Cita> findByClienteCorreoOrderByFechaDescHoraDesc(String correo);

    // Para buscar la cita solo si es del cliente para que nadie vea ni cancele citas de otros (HU-09)
    public Optional<Cita> findByIdCitaAndClienteCorreo(Integer idCita, String correo);

    // Para buscar la cita solo si es del barbero que inicio sesion (HU-16)
    public Optional<Cita> findByIdCitaAndBarberoUsuarioCorreo(Integer idCita, String correo);

    //Citas de una fecha en un estado, para mandar los recordatorios de manana (HU-20)
    public List<Cita> findByFechaAndEstado(LocalDate fecha, String estado);

    // Para bucar las citas por Id Barbero y Fecha
    public List<Cita> findByBarberoIdBarberoAndFecha(
            Integer idBarbero,
            LocalDate fecha);

    // Para buscar las citas por fecha sin discrimiar barberos
    public List<Cita> findByFecha(
            LocalDate fecha);

    // Para buscar citas del barbero sin discriminar Fechas
    public List<Cita> findByBarberoIdBarbero(
            Integer idBarbero);

    // Cuenta la cantidad total de citas registradas dentro de un rango de fechas
    long countByFechaBetween(
            LocalDate inicio,
            LocalDate fin);

    //Cuenta cantidad de citas que cumplen con el rango de fechas y el estado indicado.
    long countByFechaBetweenAndEstado(
            LocalDate inicio,
            LocalDate fin,
            String estado);

    List<Cita> findByFechaBetween(
            LocalDate inicio,
            LocalDate fin);

    // Obtiene los servicios más solicitados en un rango de fechas determinado. agrupando las citas por servicio y ordenándolas de mayor a menor demanda.
    @Query("""
SELECT c.servicio.nombre, COUNT(c)
FROM Cita c
WHERE c.fecha BETWEEN :inicio AND :fin
GROUP BY c.servicio.nombre
ORDER BY COUNT(c) DESC
""")
    List<Object[]> obtenerServiciosMasSolicitados(
            @Param("inicio") LocalDate inicio,
            @Param("fin") LocalDate fin);

    // Obtiene el rendimiento de los barberos en un rango de fechas determinado, considerando únicamente las citas atendidas y ordenándolos de mayor a menor cantidad.
    @Query("""
SELECT c.barbero.usuario.nombre,
       COUNT(c)
FROM Cita c
WHERE c.fecha BETWEEN :inicio AND :fin
AND c.estado = 'Atendida'
GROUP BY c.barbero.usuario.nombre
ORDER BY COUNT(c) DESC
""")
            
    List<Object[]> obtenerRendimientoBarberos(
            @Param("inicio") LocalDate inicio,
            @Param("fin") LocalDate fin);
}
