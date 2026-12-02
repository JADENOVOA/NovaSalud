package com.clinica.dto;
import com.clinica.entity.HorarioAtencion;
import java.time.LocalTime;
public record HorarioResponse(Long id, Long medicoId, String medico, String diaSemana,
        LocalTime horaInicio, LocalTime horaFin, Boolean disponible) {
    public static HorarioResponse from(HorarioAtencion h) {
        return new HorarioResponse(h.getId(), h.getMedico().getId(), h.getMedico().getNombre(),
                h.getDiaSemana(), h.getHoraInicio(), h.getHoraFin(), h.getDisponible());
    }
}
