package com.clinica.service;

import com.clinica.entity.AtencionSeguimiento;
import com.clinica.entity.HorarioAtencion;
import com.clinica.dto.HorarioRequest;
import com.clinica.dto.SeguimientoRequest;
import com.clinica.exception.ReglaNegocioException;
import com.clinica.exception.RecursoNoEncontradoException;
import com.clinica.repository.AtencionSeguimientoRepository;
import com.clinica.repository.HorarioAtencionRepository;
import com.clinica.repository.MedicoRepository;
import com.clinica.repository.PacienteRepository;
import com.clinica.repository.CitaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
@Transactional
public class SeguimientoHorarioService {

    private final HorarioAtencionRepository horarioRepo;
    private final AtencionSeguimientoRepository seguimientoRepo;
    private final CitaService citaService;
    private final MedicoRepository medicoRepository;
    private final PacienteRepository pacienteRepository;
    private final CitaRepository citaRepository;

    public SeguimientoHorarioService(HorarioAtencionRepository horarioRepo,
                                     AtencionSeguimientoRepository seguimientoRepo,
                                     CitaService citaService, MedicoRepository medicoRepository,
                                     PacienteRepository pacienteRepository, CitaRepository citaRepository) {
        this.horarioRepo = horarioRepo;
        this.seguimientoRepo = seguimientoRepo;
        this.citaService = citaService;
        this.medicoRepository = medicoRepository;
        this.pacienteRepository = pacienteRepository;
        this.citaRepository = citaRepository;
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

    public HorarioAtencion guardarHorario(HorarioRequest request) {
        if (!request.horaInicio().isBefore(request.horaFin())) {
            throw new ReglaNegocioException("La hora de inicio debe ser anterior a la hora de fin");
        }
        HorarioAtencion horario = new HorarioAtencion();
        horario.setMedico(medicoRepository.findById(request.medicoId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Médico no encontrado")));
        horario.setDiaSemana(request.diaSemana().trim().toUpperCase());
        horario.setHoraInicio(request.horaInicio());
        horario.setHoraFin(request.horaFin());
        horario.setDisponible(request.disponible() == null || request.disponible());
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

    public AtencionSeguimiento registrarSeguimiento(SeguimientoRequest request) {
        AtencionSeguimiento atencion = new AtencionSeguimiento();
        atencion.setPaciente(pacienteRepository.findById(request.pacienteId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Paciente no encontrado")));
        atencion.setMedico(medicoRepository.findById(request.medicoId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Médico no encontrado")));
        if (request.citaId() != null) {
            atencion.setCita(citaRepository.findById(request.citaId())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Cita no encontrada")));
        }
        atencion.setDiagnostico(request.diagnostico().trim());
        atencion.setTratamientoReceta(request.tratamientoReceta());
        atencion.setObservaciones(request.observaciones());
        return registrarSeguimiento(atencion);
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
