package com.clinica.repository;

import com.clinica.entity.AtencionSeguimiento;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface AtencionSeguimientoRepository extends JpaRepository<AtencionSeguimiento, Long> {
    List<AtencionSeguimiento> findByPacienteIdOrderByFechaRegistroDesc(Long pacienteId);
    List<AtencionSeguimiento> findByMedicoIdOrderByFechaRegistroDesc(Long medicoId);
    List<AtencionSeguimiento> findByFechaRegistroBetween(LocalDateTime inicio, LocalDateTime fin);
}