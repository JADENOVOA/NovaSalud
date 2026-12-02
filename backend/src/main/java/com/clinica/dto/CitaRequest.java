package com.clinica.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalTime;

public record CitaRequest(
        @NotNull(message = "Debe seleccionar un paciente") Long pacienteId,
        @NotNull(message = "Debe seleccionar un médico") Long medicoId,
        @NotNull(message = "Debe seleccionar una especialidad") Long especialidadId,
        @NotNull(message = "La fecha es obligatoria") @FutureOrPresent(message = "La fecha no puede estar en el pasado") LocalDate fecha,
        @NotNull(message = "La hora es obligatoria") LocalTime hora) { }
