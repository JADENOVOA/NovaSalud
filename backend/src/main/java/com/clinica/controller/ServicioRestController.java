package com.clinica.controller;

import com.clinica.dto.EspecialidadRequest;
import com.clinica.dto.EspecialidadResponse;
import com.clinica.dto.ServicioRequest;
import com.clinica.dto.ServicioResponse;
import com.clinica.service.ServicioMedicoService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Servicios y especialidades")
public class ServicioRestController {
    private final ServicioMedicoService servicioMedicoService;
    public ServicioRestController(ServicioMedicoService servicioMedicoService) { this.servicioMedicoService = servicioMedicoService; }

    @GetMapping("/servicios")
    public List<ServicioResponse> listarServicios() {
        return servicioMedicoService.listarServiciosActivos().stream().map(ServicioResponse::from).toList();
    }

    @PostMapping("/servicios")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ServicioResponse> guardarServicio(@Valid @RequestBody ServicioRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ServicioResponse.from(servicioMedicoService.guardarServicio(request)));
    }

    @DeleteMapping("/servicios/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> desactivarServicio(@PathVariable Long id) {
        return servicioMedicoService.desactivarServicio(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    @GetMapping("/especialidades")
    public List<EspecialidadResponse> listarEspecialidades() {
        return servicioMedicoService.listarEspecialidades().stream().map(EspecialidadResponse::from).toList();
    }

    @PostMapping("/especialidades")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<EspecialidadResponse> guardarEspecialidad(@Valid @RequestBody EspecialidadRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(EspecialidadResponse.from(servicioMedicoService.guardarEspecialidad(request)));
    }

    @DeleteMapping("/especialidades/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminarEspecialidad(@PathVariable Long id) {
        servicioMedicoService.eliminarEspecialidad(id);
        return ResponseEntity.noContent().build();
    }
}
