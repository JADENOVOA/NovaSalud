package com.clinica.service;

import com.clinica.entity.Especialidad;
import com.clinica.entity.Medico;
import com.clinica.entity.Paciente;
import com.clinica.repository.EspecialidadRepository;
import com.clinica.repository.MedicoRepository;
import com.clinica.repository.PacienteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class CitaCatalogoService {
    private final PacienteRepository pacientes;
    private final EspecialidadRepository especialidades;
    private final MedicoRepository medicos;

    public CitaCatalogoService(PacienteRepository pacientes, EspecialidadRepository especialidades, MedicoRepository medicos) {
        this.pacientes = pacientes;
        this.especialidades = especialidades;
        this.medicos = medicos;
    }
    public List<Paciente> pacientes() { return pacientes.findAll(); }
    public List<Especialidad> especialidades() { return especialidades.findAll(); }
    public List<Medico> medicos() { return medicos.findAll(); }
}
