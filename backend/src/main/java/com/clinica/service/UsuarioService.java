package com.clinica.service;

import com.clinica.config.Roles;
import com.clinica.dto.UsuarioRequest;
import com.clinica.dto.UsuarioResponse;
import com.clinica.dto.UsuarioUpdateRequest;
import com.clinica.entity.Usuario;
import com.clinica.exception.ReglaNegocioException;
import com.clinica.exception.RecursoNoEncontradoException;
import com.clinica.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class UsuarioService {
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar() { return usuarioRepository.findAll().stream().map(UsuarioResponse::from).toList(); }

    @Transactional(readOnly = true)
    public List<Usuario> listarPorRol(String rol) {
        String normalizado = Roles.normalizar(rol);
        return usuarioRepository.findAll().stream().filter(u -> normalizado.equals(Roles.normalizar(u.getRol()))).toList();
    }

    public UsuarioResponse crear(UsuarioRequest request) {
        String username = request.username().trim();
        validarRol(request.rol());
        if (usuarioRepository.findByUsername(username).isPresent()) throw new ReglaNegocioException("El usuario ya existe");
        Usuario usuario = new Usuario(username, passwordEncoder.encode(request.password()), Roles.normalizar(request.rol()), request.nombreCompleto());
        return UsuarioResponse.from(usuarioRepository.save(usuario));
    }

    public UsuarioResponse actualizar(Long id, UsuarioUpdateRequest request) {
        Usuario usuario = usuarioRepository.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));
        if (request.rol() != null && !request.rol().isBlank()) { validarRol(request.rol()); usuario.setRol(Roles.normalizar(request.rol())); }
        if (request.nombreCompleto() != null) usuario.setNombreCompleto(request.nombreCompleto().trim());
        if (request.activo() != null) usuario.setActivo(request.activo());
        if (request.password() != null && !request.password().isBlank()) {
            if (request.password().length() < 8) throw new ReglaNegocioException("La contraseña debe tener al menos 8 caracteres");
            usuario.setPassword(passwordEncoder.encode(request.password()));
        }
        return UsuarioResponse.from(usuarioRepository.save(usuario));
    }

    public UsuarioResponse alternarEstado(Long id) {
        Usuario usuario = usuarioRepository.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));
        usuario.setActivo(!Boolean.TRUE.equals(usuario.getActivo()));
        return UsuarioResponse.from(usuarioRepository.save(usuario));
    }

    private void validarRol(String rol) {
        if (!Roles.esRolValido(rol)) throw new ReglaNegocioException("Rol no válido (ADMIN, RECEPCIONISTA o MEDICO)");
    }
}
