package com.clinica.service;

import com.clinica.dto.RecordatorioResponse;
import com.clinica.entity.EstadoCita;
import com.clinica.repository.CitaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;

@Service
public class NotificacionService {
    private final CitaRepository citaRepository;
    public NotificacionService(CitaRepository citaRepository) { this.citaRepository = citaRepository; }

    @Transactional(readOnly = true)
    public List<RecordatorioResponse> recordatorios() {
        LocalDate hoy = LocalDate.now();
        LocalDate manana = hoy.plusDays(1);
        return citaRepository.findByFechaBetween(hoy, manana).stream()
                .filter(cita -> cita.getEstado() == EstadoCita.PROGRAMADA)
                .map(cita -> new RecordatorioResponse(cita.getId(),
                        cita.getPaciente().getNombre() + " " + cita.getPaciente().getApellido(),
                        cita.getPaciente().getTelefono() == null ? "Sin teléfono" : cita.getPaciente().getTelefono(),
                        cita.getMedico().getNombre(), cita.getEspecialidad().getNombre(),
                        cita.getFecha(), cita.getHora(), "Recordatorio: Cita programada para el "
                        + cita.getFecha() + " a las " + cita.getHora()))
                .toList();
    }
}
