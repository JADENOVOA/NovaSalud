package com.clinica.controller;

import com.clinica.dto.UsuarioRequest;
import com.clinica.dto.UsuarioResponse;
import com.clinica.dto.UsuarioUpdateRequest;
import com.clinica.dto.RecordatorioResponse;
import com.clinica.service.NotificacionService;
import com.clinica.service.UsuarioService;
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
@Tag(name = "Usuarios y notificaciones")
public class UsuarioNotificacionRestController {
    private final UsuarioService usuarioService;
    private final NotificacionService notificacionService;

    public UsuarioNotificacionRestController(UsuarioService usuarioService, NotificacionService notificacionService) {
        this.usuarioService = usuarioService;
        this.notificacionService = notificacionService;
    }

    @GetMapping("/usuarios")
    @PreAuthorize("hasRole('ADMIN')")
    public List<UsuarioResponse> listarUsuarios() { return usuarioService.listar(); }

    @PostMapping("/usuarios")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UsuarioResponse> crearUsuario(@Valid @RequestBody UsuarioRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioService.crear(request));
    }

    @PutMapping("/usuarios/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public UsuarioResponse actualizarUsuario(@PathVariable Long id, @RequestBody UsuarioUpdateRequest request) {
        return usuarioService.actualizar(id, request);
    }

    @PutMapping("/usuarios/{id}/estado")
    @PreAuthorize("hasRole('ADMIN')")
    public UsuarioResponse cambiarEstado(@PathVariable Long id) { return usuarioService.alternarEstado(id); }

    @GetMapping("/notificaciones/recordatorios")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPCIONISTA')")
    public List<RecordatorioResponse> obtenerRecordatorios() { return notificacionService.recordatorios(); }
}
