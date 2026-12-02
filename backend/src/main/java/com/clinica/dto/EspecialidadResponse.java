package com.clinica.dto;
import com.clinica.entity.Especialidad;
public record EspecialidadResponse(Long id, String nombre) {
    public static EspecialidadResponse from(Especialidad e) { return new EspecialidadResponse(e.getId(), e.getNombre()); }
}
