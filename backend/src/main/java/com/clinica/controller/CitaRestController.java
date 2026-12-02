package com.clinica.controller;

import com.clinica.dto.CitaRequest;
import com.clinica.dto.CitaResponse;
import com.clinica.service.CitaService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.FutureOrPresent;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/citas")
@Validated
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Citas")
public class CitaRestController {

    private final CitaService citaService;

    public CitaRestController(CitaService citaService) { this.citaService = citaService; }

    @GetMapping
    @Operation(summary = "Lista citas con filtros opcionales")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPCIONISTA', 'MEDICO')")
    public List<CitaResponse> listar(@RequestParam(required = false) String estado,
                                     @RequestParam(required = false) Long pacienteId) {
        var citas = estado != null && !estado.isBlank() ? citaService.listarPorEstado(estado)
                : pacienteId != null ? citaService.listarPorPaciente(pacienteId) : citaService.listarTodas();
        return citas.stream().map(CitaResponse::from).toList();
    }

    @PostMapping
    @Operation(summary = "Registra una cita y valida cruces de horario")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPCIONISTA')")
    public ResponseEntity<CitaResponse> registrar(@Valid @RequestBody CitaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(CitaResponse.from(citaService.guardar(request)));
    }

    @PutMapping("/{id}/reprogramar")
    @Operation(summary = "Reprograma una cita pendiente")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPCIONISTA')")
    public ResponseEntity<CitaResponse> reprogramar(@PathVariable Long id, @Valid @RequestBody ReprogramarRequest body) {
        return citaService.reprogramar(id, body.fecha(), body.hora()).map(CitaResponse::from)
                .map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/atender")
    @Operation(summary = "Registra el diagnóstico y atiende una cita")
    @PreAuthorize("hasAnyRole('ADMIN', 'MEDICO')")
    public ResponseEntity<Map<String, String>> atender(@PathVariable Long id, @Valid @RequestBody AtenderRequest body) {
        return citaService.marcarAtendida(id, body.diagnostico())
                ? ResponseEntity.ok(Map.of("mensaje", "Atención registrada correctamente"))
                : ResponseEntity.notFound().build();
    }

    @PutMapping("/{id}/cancelar")
    @Operation(summary = "Cancela una cita pendiente")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPCIONISTA')")
    public ResponseEntity<Map<String, String>> cancelar(@PathVariable Long id) {
        return citaService.cancelar(id) ? ResponseEntity.ok(Map.of("mensaje", "Cita cancelada correctamente"))
                : ResponseEntity.notFound().build();
    }

    public record ReprogramarRequest(@NotNull @FutureOrPresent LocalDate fecha, @NotNull LocalTime hora) { }
    public record AtenderRequest(@NotBlank String diagnostico) { }
}
