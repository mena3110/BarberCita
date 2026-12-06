/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.barbercita.repository;

/**
 *
 * @author MSI
 */
import com.barbercita.domain.Pago;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface PagoRepository extends JpaRepository<Pago, Integer> {

    // Pago de una cita (una cita solo puede tener un pago)
    public Optional<Pago> findByCitaIdCita(Integer idCita);

    // Para revisar si la cita ya tiene un pago antes de registrar otro
    public boolean existsByCitaIdCita(Integer idCita);
    
    // HU-17: Se crea una consulta derivada para recuperar los pagos de las citas de un cliente,
    // del mas reciente al mas antiguo (pago.cita.cliente.correo)
    public List<Pago> findByCitaClienteCorreoOrderByFechaDesc(String correo);

    // HU-18: Se crea una consulta derivada para recuperar los pagos de un rango de fechas
    public List<Pago> findByFechaBetweenOrderByFechaAsc(LocalDate inicio, LocalDate fin);

    // La misma consulta pero solo con los pagos de un barbero
    public List<Pago> findByFechaBetweenAndCitaBarberoIdBarberoOrderByFechaAsc(LocalDate inicio, LocalDate fin, Integer idBarbero);
    
}
