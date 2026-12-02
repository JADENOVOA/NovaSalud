package com.clinica.dto;

import com.clinica.entity.Medico;

public record MedicoResponse(Long id, String nombre, Double tarifa, Integer cupos, Long especialidadId,
                             String especialidad) {
    public static MedicoResponse from(Medico medico) {
        return new MedicoResponse(medico.getId(), medico.getNombre(), medico.getTarifa(), medico.getCupos(),
                medico.getEspecialidad().getId(), medico.getEspecialidad().getNombre());
    }
}
