package com.clinica.controller;

import com.clinica.entity.Especialidad;
import com.clinica.entity.ServicioMedico;
import com.clinica.service.ServicioMedicoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class ServicioRestController {

    private final ServicioMedicoService servicioMedicoService;

    public ServicioRestController(ServicioMedicoService servicioMedicoService) {
        this.servicioMedicoService = servicioMedicoService;
    }

    // RF-06: Servicios médicos
    @GetMapping("/servicios")
    public List<ServicioMedico> listarServicios() {
        return servicioMedicoService.listarServiciosActivos();
    }

    @PostMapping("/servicios")
    public ResponseEntity<ServicioMedico> guardarServicio(@Valid @RequestBody ServicioMedico servicio) {
        return ResponseEntity.ok(servicioMedicoService.guardarServicio(servicio));
    }

    @DeleteMapping("/servicios/{id}")
    public ResponseEntity<?> desactivarServicio(@PathVariable Long id) {
        return servicioMedicoService.desactivarServicio(id)
                ? ResponseEntity.ok().build()
                : ResponseEntity.notFound().build();
    }

    // RF-07: Especialidades
    @GetMapping("/especialidades")
    public List<Especialidad> listarEspecialidades() {
        return servicioMedicoService.listarEspecialidades();
    }

    @PostMapping("/especialidades")
    public ResponseEntity<Especialidad> guardarEspecialidad(@Valid @RequestBody Especialidad especialidad) {
        return ResponseEntity.ok(servicioMedicoService.guardarEspecialidad(especialidad));
    }

    @DeleteMapping("/especialidades/{id}")
    public ResponseEntity<?> eliminarEspecialidad(@PathVariable Long id) {
        servicioMedicoService.eliminarEspecialidad(id);
        return ResponseEntity.ok().build();
    }
}