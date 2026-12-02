package com.clinica.controller;

import com.clinica.dto.LoginRequest;
import com.clinica.dto.LoginResponse;
import com.clinica.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticación")
public class AuthRestController {
    private final AuthService authService;
    public AuthRestController(AuthService authService) { this.authService = authService; }

    @PostMapping("/login")
    @Operation(summary = "Inicia sesión y devuelve un JWT", security = {})
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        try { return ResponseEntity.ok(authService.login(request)); }
        catch (DisabledException ex) { return ResponseEntity.status(HttpStatus.FORBIDDEN).body(java.util.Map.of("error", "El usuario se encuentra desactivado")); }
        catch (BadCredentialsException ex) { return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(java.util.Map.of("error", "Credenciales incorrectas")); }
        catch (AuthenticationException ex) { return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(java.util.Map.of("error", "No fue posible autenticar al usuario")); }
    }
}
