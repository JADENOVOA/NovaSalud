package com.clinica.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalTime;

public record HorarioRequest(@NotNull Long medicoId, @NotBlank String diaSemana,
        @NotNull LocalTime horaInicio, @NotNull LocalTime horaFin, Boolean disponible) { }
