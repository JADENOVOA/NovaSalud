package com.clinica.controller;

import com.clinica.config.JwtUtil;
import com.clinica.config.Roles;
import com.clinica.entity.Usuario;
import com.clinica.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthRestController {

    private final AuthenticationManager authManager;
    private final JwtUtil jwtUtil;
    private final UsuarioRepository usuarioRepository;

    public AuthRestController(AuthenticationManager authManager, JwtUtil jwtUtil, UsuarioRepository usuarioRepository) {
        this.authManager = authManager;
        this.jwtUtil = jwtUtil;
        this.usuarioRepository = usuarioRepository;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> credenciales) {
        try {
            String username = credenciales.get("username");
            String password = credenciales.get("password");

            authManager.authenticate(new UsernamePasswordAuthenticationToken(username, password));

            Usuario usuario = usuarioRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

            if (Boolean.FALSE.equals(usuario.getActivo())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("error", "El usuario se encuentra desactivado"));
            }

            String token = jwtUtil.generarToken(usuario.getUsername(), Roles.normalizar(usuario.getRol()));

            return ResponseEntity.ok(Map.of(
                    "token", token,
                    "username", usuario.getUsername(),
                    "nombreCompleto", usuario.getNombreCompleto() != null ? usuario.getNombreCompleto() : usuario.getUsername(),
                    "rol", Roles.normalizar(usuario.getRol())
            ));
        } catch (DisabledException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "El usuario se encuentra desactivado"));
        } catch (AuthenticationException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Credenciales incorrectas"));
        }
    }
}
