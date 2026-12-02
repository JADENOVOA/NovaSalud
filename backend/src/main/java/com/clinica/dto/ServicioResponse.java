package com.clinica.dto;
import com.clinica.entity.ServicioMedico;
public record ServicioResponse(Long id, String nombre, String descripcion, Double precio,
        Long especialidadId, String especialidad, Boolean activo) {
    public static ServicioResponse from(ServicioMedico s) {
        return new ServicioResponse(s.getId(), s.getNombre(), s.getDescripcion(), s.getPrecio(),
                s.getEspecialidad() == null ? null : s.getEspecialidad().getId(),
                s.getEspecialidad() == null ? null : s.getEspecialidad().getNombre(), s.getActivo());
    }
}
