package com.clinica.repository;

import com.clinica.entity.ServicioMedico;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ServicioMedicoRepository extends JpaRepository<ServicioMedico, Long> {
    List<ServicioMedico> findByActivoTrue();
    List<ServicioMedico> findByEspecialidadId(Long especialidadId);
    List<ServicioMedico> findByNombreContainingIgnoreCase(String nombre);
}