package com.clinica.dto;

public record UsuarioUpdateRequest(String password, String rol, String nombreCompleto, Boolean activo) { }
