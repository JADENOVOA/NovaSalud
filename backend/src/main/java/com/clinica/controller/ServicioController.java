package com.clinica.controller;

import com.clinica.entity.Especialidad;
import com.clinica.service.ServicioMedicoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/servicios")
public class ServicioController {

    private final ServicioMedicoService servicioMedicoService;
    public ServicioController(ServicioMedicoService servicioMedicoService) { this.servicioMedicoService = servicioMedicoService; }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("especialidades", servicioMedicoService.listarEspecialidades());
        model.addAttribute("nuevaEspecialidad", new Especialidad());
        model.addAttribute("seccionActiva", "servicios");
        return "servicios/listar";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute("nuevaEspecialidad") Especialidad especialidad) {
        if (especialidad.getNombre() != null && !especialidad.getNombre().isBlank()) {
            servicioMedicoService.guardarEspecialidad(especialidad);
        }
        return "redirect:/servicios";
    }
}
