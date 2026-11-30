package com.clinica.service;

import com.clinica.entity.Especialidad;
import com.clinica.entity.ServicioMedico;
import com.clinica.repository.EspecialidadRepository;
import com.clinica.repository.ServicioMedicoRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class ServicioMedicoService {

    private final ServicioMedicoRepository servicioRepo;
    private final EspecialidadRepository especialidadRepo;

    public ServicioMedicoService(ServicioMedicoRepository servicioRepo, EspecialidadRepository especialidadRepo) {
        this.servicioRepo = servicioRepo;
        this.especialidadRepo = especialidadRepo;
    }

    // Servicios Médicos (RF-06)
    public List<ServicioMedico> listarServicios() {
        return servicioRepo.findAll();
    }

    public List<ServicioMedico> listarServiciosActivos() {
        return servicioRepo.findByActivoTrue();
    }

    public ServicioMedico guardarServicio(ServicioMedico servicio) {
        if (servicio.getActivo() == null) {
            servicio.setActivo(true);
        }
        return servicioRepo.save(servicio);
    }

    public Optional<ServicioMedico> buscarServicioPorId(Long id) {
        return servicioRepo.findById(id);
    }

    public boolean desactivarServicio(Long id) {
        return servicioRepo.findById(id).map(s -> {
            s.setActivo(false);
            servicioRepo.save(s);
            return true;
        }).orElse(false);
    }

    // Especialidades (RF-07)
    public List<Especialidad> listarEspecialidades() {
        return especialidadRepo.findAll();
    }

    public Especialidad guardarEspecialidad(Especialidad especialidad) {
        return especialidadRepo.save(especialidad);
    }

    public void eliminarEspecialidad(Long id) {
        especialidadRepo.deleteById(id);
    }
}