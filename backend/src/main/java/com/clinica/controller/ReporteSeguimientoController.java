package com.clinica.controller;

import com.clinica.entity.EstadoCita;
import com.clinica.service.CitaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ReporteSeguimientoController {
    private final CitaService citaService;
    public ReporteSeguimientoController(CitaService citaService) { this.citaService = citaService; }

    @GetMapping("/reportes")
    public String verReportes(Model model) {
        var todas = citaService.listarTodas();
        model.addAttribute("totalCitas", todas.size());
        model.addAttribute("programadas", todas.stream().filter(c -> c.getEstado() == EstadoCita.PROGRAMADA).count());
        model.addAttribute("atendidas", todas.stream().filter(c -> c.getEstado() == EstadoCita.ATENDIDA).count());
        model.addAttribute("canceladas", todas.stream().filter(c -> c.getEstado() == EstadoCita.CANCELADA).count());
        model.addAttribute("citasAtendidas", todas.stream().filter(c -> c.getEstado() == EstadoCita.ATENDIDA).toList());
        model.addAttribute("seccionActiva", "reportes");
        return "reportes/index";
    }

    @GetMapping("/seguimiento")
    public String verSeguimiento(Model model) {
        var historial = citaService.listarTodas().stream()
                .filter(c -> c.getEstado() == EstadoCita.ATENDIDA && c.getDiagnostico() != null).toList();
        model.addAttribute("historial", historial);
        model.addAttribute("seccionActiva", "seguimiento");
        return "seguimiento/index";
    }
}
