package com.clinica.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record MedicamentoRequest(@NotBlank String nombre, @NotBlank String categoria,
        String descripcion, @NotNull @Min(0) Integer stock, @NotNull @Min(1) Integer stockMinimo,
        LocalDate fechaVencimiento) { }
