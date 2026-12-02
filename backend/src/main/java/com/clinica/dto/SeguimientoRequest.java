package com.clinica.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record SeguimientoRequest(@NotNull Long pacienteId, @NotNull Long medicoId, Long citaId,
        @NotBlank String diagnostico, String tratamientoReceta, String observaciones) { }
