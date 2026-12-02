package com.clinica.dto;

import com.clinica.entity.AtencionSeguimiento;
import java.time.LocalDateTime;
public record SeguimientoResponse(Long id, Long pacienteId, String paciente, Long medicoId, String medico,
        Long citaId, LocalDateTime fechaRegistro, String diagnostico, String tratamientoReceta, String observaciones) {
    public static SeguimientoResponse from(AtencionSeguimiento a) {
        return new SeguimientoResponse(a.getId(), a.getPaciente().getId(), a.getPaciente().getNombre() + " " + a.getPaciente().getApellido(),
                a.getMedico().getId(), a.getMedico().getNombre(), a.getCita() == null ? null : a.getCita().getId(),
                a.getFechaRegistro(), a.getDiagnostico(), a.getTratamientoReceta(), a.getObservaciones());
    }
}
