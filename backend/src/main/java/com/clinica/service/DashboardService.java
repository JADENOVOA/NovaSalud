package com.clinica.service;

import com.clinica.entity.Cita;
import com.clinica.entity.EstadoCita;
import com.clinica.repository.CitaRepository;
import com.clinica.repository.MedicoRepository;
import com.clinica.repository.PacienteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class DashboardService {
    private final PacienteRepository pacientes;
    private final CitaRepository citas;
    private final MedicoRepository medicos;
    public DashboardService(PacienteRepository pacientes, CitaRepository citas, MedicoRepository medicos) {
        this.pacientes = pacientes; this.citas = citas; this.medicos = medicos;
    }
    public DashboardData cargar() {
        List<Cita> todas = citas.findAll();
        LocalDate hoy = LocalDate.now();
        return new DashboardData(pacientes.count(), todas.stream().filter(c -> hoy.equals(c.getFecha())).count(),
                medicos.count(), todas.stream().filter(c -> c.getEstado() == EstadoCita.PROGRAMADA).count(),
                citas.findByOrderByFechaDescHoraDesc());
    }
    public record DashboardData(long totalPacientes, long citasHoy, long totalMedicos,
            long totalPendientes, List<Cita> proximasCitas) { }
}
