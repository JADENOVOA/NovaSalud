package com.clinica.service;

import com.clinica.entity.Paciente;
import com.clinica.dto.PacienteRequest;
import com.clinica.repository.PacienteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class PacienteService {

    private final PacienteRepository pacienteRepository;

    public PacienteService(PacienteRepository pacienteRepository) {
        this.pacienteRepository = pacienteRepository;
    }

    @Transactional(readOnly = true)
    public List<Paciente> listarTodos() {
        return pacienteRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Paciente> buscar(String filtro) {
        return pacienteRepository.findByDniContainingOrNombreContainingIgnoreCaseOrApellidoContainingIgnoreCase(
                filtro, filtro, filtro);
    }

    @Transactional(readOnly = true)
    public Optional<Paciente> buscarPorId(Long id) {
        return pacienteRepository.findById(id);
    }

    public Paciente guardar(PacienteRequest request) {
        Paciente paciente = new Paciente();
        copiarDatos(paciente, request);
        return pacienteRepository.save(paciente);
    }

    public Optional<Paciente> actualizar(Long id, PacienteRequest datos) {
        return pacienteRepository.findById(id).map(p -> {
            copiarDatos(p, datos);
            return pacienteRepository.save(p);
        });
    }

    private void copiarDatos(Paciente paciente, PacienteRequest request) {
        paciente.setNombre(request.nombre().trim());
        paciente.setApellido(request.apellido().trim());
        paciente.setDni(request.dni().trim());
        paciente.setTelefono(request.telefono());
    }

    public void eliminar(Long id) {
        pacienteRepository.deleteById(id);
    }
}
