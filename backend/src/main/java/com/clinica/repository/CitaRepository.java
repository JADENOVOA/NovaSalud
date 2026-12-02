package com.clinica.repository;

import com.clinica.entity.Cita;
import com.clinica.entity.EstadoCita;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

public interface CitaRepository extends JpaRepository<Cita, Long> {
    List<Cita> findByOrderByFechaDescHoraDesc();
    List<Cita> findByEstadoOrderByFechaDescHoraDesc(EstadoCita estado);
    List<Cita> findByPacienteIdOrderByFechaDescHoraDesc(Long pacienteId);
    List<Cita> findByFechaBetween(LocalDate inicio, LocalDate fin);
    List<Cita> findByFechaAndEstado(LocalDate fecha, EstadoCita estado);
}
