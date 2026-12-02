package com.clinica.service;

import com.clinica.dto.CitaRequest;
import com.clinica.entity.Cita;
import com.clinica.entity.EstadoCita;
import com.clinica.exception.ReglaNegocioException;
import com.clinica.exception.RecursoNoEncontradoException;
import com.clinica.repository.CitaRepository;
import com.clinica.repository.EspecialidadRepository;
import com.clinica.repository.MedicoRepository;
import com.clinica.repository.PacienteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class CitaService {
    private static final long DURACION_CITA_MINUTOS = 30;

    private final CitaRepository citaRepository;
    private final PacienteRepository pacienteRepository;
    private final MedicoRepository medicoRepository;
    private final EspecialidadRepository especialidadRepository;

    public CitaService(CitaRepository citaRepository, PacienteRepository pacienteRepository,
                       MedicoRepository medicoRepository, EspecialidadRepository especialidadRepository) {
        this.citaRepository = citaRepository;
        this.pacienteRepository = pacienteRepository;
        this.medicoRepository = medicoRepository;
        this.especialidadRepository = especialidadRepository;
    }

    @Transactional(readOnly = true)
    public List<Cita> listarTodas() { return citaRepository.findByOrderByFechaDescHoraDesc(); }

    @Transactional(readOnly = true)
    public List<Cita> listarPorEstado(String estado) {
        EstadoCita valor = parsearEstado(estado);
        return citaRepository.findByEstadoOrderByFechaDescHoraDesc(valor);
    }

    @Transactional(readOnly = true)
    public List<Cita> listarPorPaciente(Long pacienteId) {
        return citaRepository.findByPacienteIdOrderByFechaDescHoraDesc(pacienteId);
    }

    public Cita guardar(CitaRequest request) {
        validarFechaHora(request.fecha(), request.hora());
        Cita cita = new Cita();
        cita.setPaciente(pacienteRepository.findById(request.pacienteId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Paciente no encontrado")));
        var medico = medicoRepository.findById(request.medicoId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Médico no encontrado"));
        cita.setMedico(medico);
        cita.setEspecialidad(especialidadRepository.findById(request.especialidadId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Especialidad no encontrada")));
        if (!medico.getEspecialidad().getId().equals(request.especialidadId())) {
            throw new ReglaNegocioException("La especialidad seleccionada no corresponde al médico");
        }
        cita.setFecha(request.fecha());
        cita.setHora(request.hora());
        cita.setEstado(EstadoCita.PROGRAMADA);
        validarCruce(cita, null);
        return citaRepository.save(cita);
    }

    @Transactional(readOnly = true)
    public Optional<Cita> buscarPorId(Long id) { return citaRepository.findById(id); }

    public Optional<Cita> reprogramar(Long id, LocalDate nuevaFecha, LocalTime nuevaHora) {
        validarFechaHora(nuevaFecha, nuevaHora);
        Cita cita = citaRepository.findById(id).orElse(null);
        if (cita == null) return Optional.empty();
        exigirProgramada(cita);
        cita.setFecha(nuevaFecha);
        cita.setHora(nuevaHora);
        validarCruce(cita, id);
        return Optional.of(citaRepository.save(cita));
    }

    public boolean cancelar(Long id) {
        Cita cita = citaRepository.findById(id).orElse(null);
        if (cita == null) return false;
        exigirProgramada(cita);
        cita.setEstado(EstadoCita.CANCELADA);
        return true;
    }

    public boolean marcarAtendida(Long id) { return marcarAtendida(id, null); }

    public boolean marcarAtendida(Long id, String diagnostico) {
        Cita cita = citaRepository.findById(id).orElse(null);
        if (cita == null) return false;
        exigirProgramada(cita);
        cita.setEstado(EstadoCita.ATENDIDA);
        if (diagnostico != null && !diagnostico.isBlank()) cita.setDiagnostico(diagnostico.trim());
        return true;
    }

    private void validarCruce(Cita propuesta, Long excluirId) {
        boolean cruce = citaRepository.findByFechaAndEstado(propuesta.getFecha(), EstadoCita.PROGRAMADA).stream()
                .filter(actual -> !actual.getId().equals(excluirId))
                .filter(actual -> actual.getMedico() != null && actual.getPaciente() != null)
                .anyMatch(actual -> {
                    long minutosEntreCitas = Math.abs(ChronoUnit.MINUTES.between(actual.getHora(), propuesta.getHora()));
                    boolean mismoProfesional = actual.getMedico().getId().equals(propuesta.getMedico().getId());
                    boolean mismoPaciente = actual.getPaciente().getId().equals(propuesta.getPaciente().getId());
                    return minutosEntreCitas < DURACION_CITA_MINUTOS && (mismoProfesional || mismoPaciente);
                });
        if (cruce) throw new ReglaNegocioException("El paciente o el médico ya tiene una cita en ese horario");
    }

    private void validarFechaHora(LocalDate fecha, LocalTime hora) {
        if (LocalDateTime.of(fecha, hora).isBefore(LocalDateTime.now())) {
            throw new ReglaNegocioException("La fecha y hora de la cita no pueden estar en el pasado");
        }
    }

    private void exigirProgramada(Cita cita) {
        if (cita.getEstado() != EstadoCita.PROGRAMADA) {
            throw new ReglaNegocioException("Solo se pueden modificar citas en estado PROGRAMADA");
        }
    }

    private EstadoCita parsearEstado(String valor) {
        try { return EstadoCita.valueOf(valor.trim().toUpperCase()); }
        catch (RuntimeException ex) { throw new ReglaNegocioException("Estado de cita no válido"); }
    }
}
