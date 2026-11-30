package com.clinica.controller;

import com.clinica.entity.AtencionSeguimiento;
import com.clinica.entity.HorarioAtencion;
import com.clinica.service.SeguimientoHorarioService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class SeguimientoHorarioRestController {

    private final SeguimientoHorarioService service;

    public SeguimientoHorarioRestController(SeguimientoHorarioService service) {
        this.service = service;
    }

    // RF-18: Horarios de atención
    @GetMapping("/horarios")
    public List<HorarioAtencion> listarHorarios(@RequestParam(required = false) Long medicoId) {
        if (medicoId != null) {
            return service.listarHorariosPorMedico(medicoId);
        }
        return service.listarTodosHorarios();
    }

    @PostMapping("/horarios")
    public ResponseEntity<HorarioAtencion> guardarHorario(@Valid @RequestBody HorarioAtencion horario) {
        return ResponseEntity.ok(service.guardarHorario(horario));
    }

    @DeleteMapping("/horarios/{id}")
    public ResponseEntity<?> eliminarHorario(@PathVariable Long id) {
        service.eliminarHorario(id);
        return ResponseEntity.ok().build();
    }

    // RF-19: Registrar seguimiento del paciente
    @PostMapping("/seguimientos")
    public ResponseEntity<AtencionSeguimiento> registrarSeguimiento(@Valid @RequestBody AtencionSeguimiento atencion) {
        return ResponseEntity.ok(service.registrarSeguimiento(atencion));
    }

    // RF-20: Consultar historial de atenciones por paciente
    @GetMapping("/seguimientos/paciente/{pacienteId}")
    public List<AtencionSeguimiento> historialPaciente(@PathVariable Long pacienteId) {
        return service.historialPorPaciente(pacienteId);
    }

    // RF-15: Generar reporte de atenciones por rango de fechas
    @GetMapping("/reportes/atenciones")
    public List<AtencionSeguimiento> reporteAtenciones(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        return service.reporteAtenciones(inicio, fin);
    }
}