package com.clinica.dto;

import com.clinica.entity.Usuario;

public record UsuarioResponse(Long id, String username, String nombreCompleto, String rol, Boolean activo) {
    public static UsuarioResponse from(Usuario usuario) {
        return new UsuarioResponse(usuario.getId(), usuario.getUsername(), usuario.getNombreCompleto(),
                usuario.getRol(), usuario.getActivo());
    }
}
