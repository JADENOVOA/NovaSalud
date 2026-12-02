package com.clinica.dto;

import com.clinica.entity.MedicamentoInsumo;
import java.time.LocalDate;

public record MedicamentoResponse(Long id, String nombre, String categoria, String descripcion,
        Integer stock, Integer stockMinimo, LocalDate fechaVencimiento) {
    public static MedicamentoResponse from(MedicamentoInsumo item) {
        return new MedicamentoResponse(item.getId(), item.getNombre(), item.getCategoria(), item.getDescripcion(),
                item.getStock(), item.getStockMinimo(), item.getFechaVencimiento());
    }
}
