package com.clinica.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public record RecordatorioResponse(Long citaId, String paciente, String telefono, String medico,
        String especialidad, LocalDate fecha, LocalTime hora, String mensaje) { }
