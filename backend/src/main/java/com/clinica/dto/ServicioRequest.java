package com.clinica.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ServicioRequest(@NotBlank String nombre, String descripcion, @NotNull @Positive Double precio,
        Long especialidadId, Boolean activo) { }
