package com.clinica.controller;

import com.clinica.dto.MedicoRequest;
import com.clinica.dto.MedicoResponse;
import com.clinica.entity.Medico;
import com.clinica.service.MedicoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.List;

@RestController
@RequestMapping("/api/medicos")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Médicos")
public class MedicoRestController {

    private final MedicoService service;

    public MedicoRestController(MedicoService service) {
        this.service = service;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPCIONISTA', 'MEDICO')")
    public List<MedicoResponse> listar() {
        return service.listar().stream().map(MedicoResponse::from).toList();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPCIONISTA', 'MEDICO')")
    public MedicoResponse buscar(@PathVariable Long id) {
        return MedicoResponse.from(service.buscar(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<MedicoResponse> crear(@Valid @RequestBody MedicoRequest request) {
        Medico creado = service.crear(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(MedicoResponse.from(creado));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public MedicoResponse actualizar(@PathVariable Long id,
                             @Valid @RequestBody MedicoRequest request) {
        return MedicoResponse.from(service.actualizar(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
