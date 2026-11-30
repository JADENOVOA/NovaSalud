package com.clinica.service;

import com.clinica.entity.Cita;
import com.clinica.repository.CitaRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Service
public class CitaService {

    private final CitaRepository citaRepository;

    public CitaService(CitaRepository citaRepository) {
        this.citaRepository = citaRepository;
    }

    public List<Cita> listarTodas() {
        return citaRepository.findByOrderByFechaDescHoraDesc();
    }

    public List<Cita> listarPorEstado(String estado) {
        return citaRepository.findByEstadoIgnoreCaseOrderByFechaDescHoraDesc(estado);
    }

    public List<Cita> listarPorPaciente(Long pacienteId) {
        return citaRepository.findByPacienteIdOrderByFechaDescHoraDesc(pacienteId);
    }

    public Cita guardar(Cita cita) {
        if (cita.getEstado() == null || cita.getEstado().isBlank()) {
            cita.setEstado("PROGRAMADA");
        }
        return citaRepository.save(cita);
    }

    public Optional<Cita> buscarPorId(Long id) {
        return citaRepository.findById(id);
    }

    // RF-10: Modificar fecha y hora de cita
    public Optional<Cita> reprogramar(Long id, LocalDate nuevaFecha, LocalTime nuevaHora) {
        return citaRepository.findById(id).map(cita -> {
            cita.setFecha(nuevaFecha);
            cita.setHora(nuevaHora);
            return citaRepository.save(cita);
        });
    }

    // RF-11: Cancelar cita
    public boolean cancelar(Long id) {
        return citaRepository.findById(id).map(cita -> {
            cita.setEstado("CANCELADA");
            citaRepository.save(cita);
            return true;
        }).orElse(false);
    }

    // Marcar como atendida tras registrar seguimiento
    public boolean marcarAtendida(Long id) {
        return marcarAtendida(id, null);
    }

    public boolean marcarAtendida(Long id, String diagnostico) {
        return citaRepository.findById(id).map(cita -> {
            cita.setEstado("ATENDIDA");
            if (diagnostico != null && !diagnostico.isBlank()) {
                cita.setDiagnostico(diagnostico.trim());
            }
            citaRepository.save(cita);
            return true;
        }).orElse(false);
    }
} 