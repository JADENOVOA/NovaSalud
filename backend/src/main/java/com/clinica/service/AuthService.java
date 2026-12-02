package com.clinica.service;

import com.clinica.config.JwtUtil;
import com.clinica.config.Roles;
import com.clinica.dto.LoginRequest;
import com.clinica.dto.LoginResponse;
import com.clinica.repository.UsuarioRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final UsuarioRepository usuarioRepository;
    private final JwtUtil jwtUtil;

    public AuthService(AuthenticationManager authenticationManager, UsuarioRepository usuarioRepository, JwtUtil jwtUtil) {
        this.authenticationManager = authenticationManager;
        this.usuarioRepository = usuarioRepository;
        this.jwtUtil = jwtUtil;
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.username(), request.password()));
        var usuario = usuarioRepository.findByUsername(request.username())
                .orElseThrow(() -> new org.springframework.security.core.userdetails.UsernameNotFoundException("Usuario no encontrado"));
        String rol = Roles.normalizar(usuario.getRol());
        return new LoginResponse(jwtUtil.generarToken(usuario.getUsername(), rol), usuario.getUsername(),
                usuario.getNombreCompleto() == null ? usuario.getUsername() : usuario.getNombreCompleto(), rol);
    }
}
