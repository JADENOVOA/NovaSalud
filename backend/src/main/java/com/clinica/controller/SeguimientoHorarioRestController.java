package com.clinica.controller;

import com.clinica.dto.HorarioRequest;
import com.clinica.dto.HorarioResponse;
import com.clinica.dto.SeguimientoRequest;
import com.clinica.dto.SeguimientoResponse;
import com.clinica.service.SeguimientoHorarioService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Horarios y seguimiento")
public class SeguimientoHorarioRestController {
    private final SeguimientoHorarioService service;
    public SeguimientoHorarioRestController(SeguimientoHorarioService service) { this.service = service; }

    @GetMapping("/horarios")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPCIONISTA', 'MEDICO')")
    public List<HorarioResponse> listarHorarios(@RequestParam(required = false) Long medicoId) {
        var horarios = medicoId == null ? service.listarTodosHorarios() : service.listarHorariosPorMedico(medicoId);
        return horarios.stream().map(HorarioResponse::from).toList();
    }

    @PostMapping("/horarios")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<HorarioResponse> guardarHorario(@Valid @RequestBody HorarioRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(HorarioResponse.from(service.guardarHorario(request)));
    }

    @DeleteMapping("/horarios/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminarHorario(@PathVariable Long id) {
        service.eliminarHorario(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/seguimientos")
    @PreAuthorize("hasAnyRole('ADMIN', 'MEDICO')")
    public ResponseEntity<SeguimientoResponse> registrarSeguimiento(@Valid @RequestBody SeguimientoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(SeguimientoResponse.from(service.registrarSeguimiento(request)));
    }

    @GetMapping("/seguimientos/paciente/{pacienteId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MEDICO')")
    public List<SeguimientoResponse> historialPaciente(@PathVariable Long pacienteId) {
        return service.historialPorPaciente(pacienteId).stream().map(SeguimientoResponse::from).toList();
    }

    @GetMapping("/reportes/atenciones")
    @PreAuthorize("hasRole('ADMIN')")
    public List<SeguimientoResponse> reporteAtenciones(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        return service.reporteAtenciones(inicio, fin).stream().map(SeguimientoResponse::from).toList();
    }
}
