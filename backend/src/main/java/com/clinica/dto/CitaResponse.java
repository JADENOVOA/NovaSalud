package com.clinica.dto;

import com.clinica.entity.Cita;
import java.time.LocalDate;
import java.time.LocalTime;

public record CitaResponse(Long id, PacienteResponse paciente, Long medicoId, String medico,
        Long especialidadId, String especialidad, LocalDate fecha, LocalTime hora,
        String estado, String diagnostico) {
    public static CitaResponse from(Cita cita) {
        return new CitaResponse(cita.getId(), PacienteResponse.from(cita.getPaciente()),
                cita.getMedico() == null ? null : cita.getMedico().getId(),
                cita.getMedico() == null ? null : cita.getMedico().getNombre(),
                cita.getEspecialidad() == null ? null : cita.getEspecialidad().getId(),
                cita.getEspecialidad() == null ? null : cita.getEspecialidad().getNombre(),
                cita.getFecha(), cita.getHora(), cita.getEstado() == null ? null : cita.getEstado().name(), cita.getDiagnostico());
    }
}
