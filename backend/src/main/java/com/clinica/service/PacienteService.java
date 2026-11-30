package com.clinica.service;

import com.clinica.entity.Paciente;
import com.clinica.repository.PacienteRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class PacienteService {

    private final PacienteRepository pacienteRepository;

    public PacienteService(PacienteRepository pacienteRepository) {
        this.pacienteRepository = pacienteRepository;
    }

    public List<Paciente> listarTodos() {
        return pacienteRepository.findAll();
    }

    public List<Paciente> buscar(String filtro) {
        return pacienteRepository.findByDniContainingOrNombreContainingIgnoreCaseOrApellidoContainingIgnoreCase(
                filtro, filtro, filtro);
    }

    public Optional<Paciente> buscarPorId(Long id) {
        return pacienteRepository.findById(id);
    }

    public Paciente guardar(Paciente paciente) {
        return pacienteRepository.save(paciente);
    }

    public Optional<Paciente> actualizar(Long id, Paciente datos) {
        return pacienteRepository.findById(id).map(p -> {
            p.setNombre(datos.getNombre());
            p.setApellido(datos.getApellido());
            p.setDni(datos.getDni());
            p.setTelefono(datos.getTelefono());
            return pacienteRepository.save(p);
        });
    }

    public void eliminar(Long id) {
        pacienteRepository.deleteById(id);
    }
}