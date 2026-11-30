package com.clinica.controller;

import com.clinica.entity.Cita;
import com.clinica.service.CitaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/citas")
@CrossOrigin(origins = "*")
public class CitaRestController {

    private final CitaService citaService;

    public CitaRestController(CitaService citaService) {
        this.citaService = citaService;
    }

    // RF-09 y RF-14: Consultar citas (todas o filtradas por estado: PROGRAMADA, ATENDIDA, CANCELADA)
    @GetMapping
    public List<Cita> listar(@RequestParam(required = false) String estado,
                             @RequestParam(required = false) Long pacienteId) {
        if (estado != null && !estado.isBlank()) {
            return citaService.listarPorEstado(estado);
        }
        if (pacienteId != null) {
            return citaService.listarPorPaciente(pacienteId);
        }
        return citaService.listarTodas();
    }

    // RF-08: Registrar cita
    @PostMapping
    public ResponseEntity<Cita> registrar(@Valid @RequestBody Cita cita) {
        return ResponseEntity.ok(citaService.guardar(cita));
    }

    // RF-10: Modificar fecha y hora de cita
    @PutMapping("/{id}/reprogramar")
    public ResponseEntity<?> reprogramar(@PathVariable Long id, @RequestBody Map<String, String> body) {
        LocalDate fecha = LocalDate.parse(body.get("fecha"));
        LocalTime hora = LocalTime.parse(body.get("hora"));
        return citaService.reprogramar(id, fecha, hora)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }


    // Registrar el diagnóstico y cerrar la cita como atendida.
    @PutMapping("/{id}/atender")
    public ResponseEntity<?> atender(@PathVariable Long id, @RequestBody Map<String, String> body) {
        String diagnostico = body.get("diagnostico");
        if (diagnostico == null || diagnostico.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "El diagnóstico es obligatorio"));
        }
        return citaService.marcarAtendida(id, diagnostico.trim())
                ? ResponseEntity.ok(Map.of("mensaje", "Atención registrada correctamente"))
                : ResponseEntity.notFound().build();
    }

    // RF-11: Cancelar cita
    @PutMapping("/{id}/cancelar")
    public ResponseEntity<?> cancelar(@PathVariable Long id) {
        return citaService.cancelar(id)
                ? ResponseEntity.ok(Map.of("mensaje", "Cita cancelada correctamente"))
                : ResponseEntity.notFound().build();
    }
}