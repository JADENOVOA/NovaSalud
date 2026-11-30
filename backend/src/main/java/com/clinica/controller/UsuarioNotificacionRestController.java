package com.clinica.controller;

import com.clinica.config.Roles;
import com.clinica.entity.Cita;
import com.clinica.entity.Usuario;
import com.clinica.repository.CitaRepository;
import com.clinica.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class UsuarioNotificacionRestController {

    private final UsuarioRepository usuarioRepository;
    private final CitaRepository citaRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioNotificacionRestController(UsuarioRepository usuarioRepository,
                                             CitaRepository citaRepository,
                                             PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.citaRepository = citaRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // RF-17: Listar, registrar, editar y activar/desactivar usuarios (Solo ADMIN)
    @GetMapping("/usuarios")
    public List<Usuario> listarUsuarios() {
        return usuarioRepository.findAll();
    }

    @PostMapping("/usuarios")
    public ResponseEntity<?> crearUsuario(@RequestBody Usuario usuario) {
        if (usuario.getUsername() == null || usuario.getUsername().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "El nombre de usuario es obligatorio"));
        }
        if (usuario.getPassword() == null || usuario.getPassword().length() < 6) {
            return ResponseEntity.badRequest().body(Map.of("error", "La contraseña debe tener al menos 6 caracteres"));
        }
        if (!Roles.esRolValido(usuario.getRol())) {
            return ResponseEntity.badRequest().body(Map.of("error", "Rol no válido (ADMIN, RECEPCIONISTA o MEDICO)"));
        }
        usuario.setUsername(usuario.getUsername().trim());
        if (usuarioRepository.findByUsername(usuario.getUsername()).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", "El nombre de usuario ya existe"));
        }
        usuario.setId(null);
        usuario.setRol(Roles.normalizar(usuario.getRol()));
        usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
        if (usuario.getActivo() == null) usuario.setActivo(true);
        return ResponseEntity.ok(usuarioRepository.save(usuario));
    }

    @PutMapping("/usuarios/{id}")
    public ResponseEntity<?> actualizarUsuario(@PathVariable Long id, @RequestBody Usuario datos) {
        if (datos.getRol() != null && !Roles.esRolValido(datos.getRol())) {
            return ResponseEntity.badRequest().body(Map.of("error", "Rol no válido (ADMIN, RECEPCIONISTA o MEDICO)"));
        }
        if (datos.getPassword() != null && !datos.getPassword().isBlank() && datos.getPassword().length() < 6) {
            return ResponseEntity.badRequest().body(Map.of("error", "La contraseña debe tener al menos 6 caracteres"));
        }
        return usuarioRepository.findById(id).<ResponseEntity<?>>map(u -> {
            u.setNombreCompleto(datos.getNombreCompleto());
            if (datos.getRol() != null) u.setRol(Roles.normalizar(datos.getRol()));
            if (datos.getActivo() != null) u.setActivo(datos.getActivo());
            if (datos.getPassword() != null && !datos.getPassword().isBlank()) {
                u.setPassword(passwordEncoder.encode(datos.getPassword()));
            }
            return ResponseEntity.ok(usuarioRepository.save(u));
        }).orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/usuarios/{id}/estado")
    public ResponseEntity<?> cambiarEstado(@PathVariable Long id) {
        return usuarioRepository.findById(id).map(u -> {
            u.setActivo(!Boolean.TRUE.equals(u.getActivo()));
            usuarioRepository.save(u);
            return ResponseEntity.ok(Map.of("id", u.getId(), "activo", u.getActivo()));
        }).orElse(ResponseEntity.notFound().build());
    }

    // RF-16: Obtener recordatorios de citas próximas (hoy y mañana)
    @GetMapping("/notificaciones/recordatorios")
    public List<Map<String, Object>> obtenerRecordatorios() {
        LocalDate hoy = LocalDate.now();
        LocalDate manana = hoy.plusDays(1);
        List<Cita> proximas = citaRepository.findByFechaBetween(hoy, manana);

        return proximas.stream()
                .filter(c -> "PROGRAMADA".equalsIgnoreCase(c.getEstado()))
                .map(c -> Map.<String, Object>of(
                        "citaId", c.getId(),
                        "paciente", c.getPaciente().getNombre() + " " + c.getPaciente().getApellido(),
                        "telefono", c.getPaciente().getTelefono() != null ? c.getPaciente().getTelefono() : "Sin teléfono",
                        "medico", c.getMedico(),
                        "especialidad", c.getEspecialidad(),
                        "fecha", c.getFecha(),
                        "hora", c.getHora(),
                        "mensaje", "Recordatorio: Cita programada para el " + c.getFecha() + " a las " + c.getHora()
                ))
                .toList();
    }
}