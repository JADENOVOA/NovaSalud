package com.clinica.dto;

import com.clinica.entity.Paciente;

public record PacienteResponse(Long id, String nombre, String apellido, String dni, String telefono) {
    public static PacienteResponse from(Paciente paciente) {
        return new PacienteResponse(paciente.getId(), paciente.getNombre(), paciente.getApellido(),
                paciente.getDni(), paciente.getTelefono());
    }
}
