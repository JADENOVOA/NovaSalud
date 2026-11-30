package com.clinica.repository;

import com.clinica.entity.HorarioAtencion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface HorarioAtencionRepository extends JpaRepository<HorarioAtencion, Long> {
    List<HorarioAtencion> findByMedicoIdAndDisponibleTrue(Long medicoId);
    List<HorarioAtencion> findByDiaSemanaIgnoreCaseAndDisponibleTrue(String diaSemana);
}