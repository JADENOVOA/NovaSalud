package com.clinica.controller;

import com.clinica.service.DashboardService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {
    private final DashboardService dashboardService;
    public DashboardController(DashboardService dashboardService) { this.dashboardService = dashboardService; }

    @GetMapping({"/", "/dashboard"})
    public String dashboard(Model model) {
        var resumen = dashboardService.cargar();
        model.addAttribute("seccionActiva", "inicio");
        model.addAttribute("totalPacientes", resumen.totalPacientes());
        model.addAttribute("citasHoy", resumen.citasHoy());
        model.addAttribute("totalMedicos", resumen.totalMedicos());
        model.addAttribute("totalPendientes", resumen.totalPendientes());
        model.addAttribute("proximasCitas", resumen.proximasCitas());
        return "dashboard";
    }
}
