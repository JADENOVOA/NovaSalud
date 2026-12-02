package com.clinica.controller;

import com.clinica.dto.PacienteRequest;
import com.clinica.dto.PacienteResponse;
import com.clinica.service.PacienteService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/pacientes")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Pacientes")
public class PacienteRestController {

    private final PacienteService pacienteService;

    public PacienteRestController(PacienteService pacienteService) { this.pacienteService = pacienteService; }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPCIONISTA', 'MEDICO')")
    public List<PacienteResponse> listar(@RequestParam(required = false) String q) {
        return (q != null && !q.isBlank() ? pacienteService.buscar(q) : pacienteService.listarTodos())
                .stream().map(PacienteResponse::from).toList();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPCIONISTA', 'MEDICO')")
    public ResponseEntity<PacienteResponse> obtenerPorId(@PathVariable Long id) {
        return pacienteService.buscarPorId(id).map(PacienteResponse::from)
                .map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPCIONISTA')")
    public ResponseEntity<PacienteResponse> registrar(@Valid @RequestBody PacienteRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(PacienteResponse.from(pacienteService.guardar(request)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPCIONISTA')")
    public ResponseEntity<PacienteResponse> actualizar(@PathVariable Long id,
                                                       @Valid @RequestBody PacienteRequest request) {
        return pacienteService.actualizar(id, request).map(PacienteResponse::from)
                .map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
}
