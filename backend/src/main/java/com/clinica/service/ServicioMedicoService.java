package com.clinica.service;

import com.clinica.entity.Especialidad;
import com.clinica.entity.ServicioMedico;
import com.clinica.dto.ServicioRequest;
import com.clinica.dto.EspecialidadRequest;
import com.clinica.exception.ReglaNegocioException;
import com.clinica.exception.RecursoNoEncontradoException;
import com.clinica.repository.EspecialidadRepository;
import com.clinica.repository.ServicioMedicoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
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

    public ServicioMedico guardarServicio(ServicioRequest request) {
        ServicioMedico servicio = new ServicioMedico();
        servicio.setNombre(request.nombre().trim());
        servicio.setDescripcion(request.descripcion());
        servicio.setPrecio(request.precio());
        if (request.especialidadId() != null) {
            servicio.setEspecialidad(especialidadRepo.findById(request.especialidadId())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Especialidad no encontrada")));
        }
        servicio.setActivo(request.activo() == null || request.activo());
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

    public Especialidad guardarEspecialidad(EspecialidadRequest request) {
        String nombre = request.nombre().trim();
        if (especialidadRepo.findAll().stream().anyMatch(e -> e.getNombre().equalsIgnoreCase(nombre))) {
            throw new ReglaNegocioException("La especialidad ya está registrada");
        }
        return especialidadRepo.save(new Especialidad(nombre));
    }

    public void eliminarEspecialidad(Long id) {
        especialidadRepo.deleteById(id);
    }
}
