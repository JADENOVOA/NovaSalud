package com.clinica.service;

import com.clinica.entity.AtencionSeguimiento;
import com.clinica.entity.HorarioAtencion;
import com.clinica.repository.AtencionSeguimientoRepository;
import com.clinica.repository.HorarioAtencionRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
public class SeguimientoHorarioService {

    private final HorarioAtencionRepository horarioRepo;
    private final AtencionSeguimientoRepository seguimientoRepo;
    private final CitaService citaService;

    public SeguimientoHorarioService(HorarioAtencionRepository horarioRepo,
                                     AtencionSeguimientoRepository seguimientoRepo,
                                     CitaService citaService) {
        this.horarioRepo = horarioRepo;
        this.seguimientoRepo = seguimientoRepo;
        this.citaService = citaService;
    }

    // Horarios de Atención (RF-18)
    public List<HorarioAtencion> listarTodosHorarios() {
        return horarioRepo.findAll();
    }

    public List<HorarioAtencion> listarHorariosPorMedico(Long medicoId) {
        return horarioRepo.findByMedicoIdAndDisponibleTrue(medicoId);
    }

    public HorarioAtencion guardarHorario(HorarioAtencion horario) {
        if (horario.getDisponible() == null) {
            horario.setDisponible(true);
        }
        return horarioRepo.save(horario);
    }

    public void eliminarHorario(Long id) {
        horarioRepo.deleteById(id);
    }

    // Seguimiento Clínico e Historial (RF-19, RF-20, RF-15)
    public AtencionSeguimiento registrarSeguimiento(AtencionSeguimiento atencion) {
        if (atencion.getFechaRegistro() == null) {
            atencion.setFechaRegistro(LocalDateTime.now());
        }
        AtencionSeguimiento guardada = seguimientoRepo.save(atencion);

        // Si viene asociada a una cita, la marcamos como ATENDIDA automáticamente
        if (guardada.getCita() != null && guardada.getCita().getId() != null) {
            citaService.marcarAtendida(guardada.getCita().getId());
        }
        return guardada;
    }

    public List<AtencionSeguimiento> historialPorPaciente(Long pacienteId) {
        return seguimientoRepo.findByPacienteIdOrderByFechaRegistroDesc(pacienteId);
    }

    public List<AtencionSeguimiento> reporteAtenciones(LocalDate inicio, LocalDate fin) {
        if (inicio != null && fin != null) {
            return seguimientoRepo.findByFechaRegistroBetween(inicio.atStartOfDay(), fin.atTime(LocalTime.MAX));
        }
        return seguimientoRepo.findAll();
    }
}