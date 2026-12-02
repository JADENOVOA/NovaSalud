package com.clinica.controller;

import com.clinica.dto.CitaRequest;
import com.clinica.entity.Cita;
import com.clinica.service.CitaService;
import com.clinica.service.CitaCatalogoService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.time.LocalTime;

@Controller
@RequestMapping("/citas")
public class CitaController {
    private final CitaService citaService;
    private final CitaCatalogoService catalogos;

    public CitaController(CitaService citaService, CitaCatalogoService catalogos) {
        this.citaService = citaService;
        this.catalogos = catalogos;
    }

    @GetMapping
    public String listar(Model model, Authentication auth) {
        model.addAttribute("citas", citaService.listarTodas());
        model.addAttribute("seccionActiva", "citas");
        return "citas/listar";
    }

    @GetMapping("/registrar")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPCIONISTA')")
    public String registrarForm(Model model) {
        model.addAttribute("pacientes", catalogos.pacientes());
        model.addAttribute("especialidades", catalogos.especialidades());
        model.addAttribute("medicos", catalogos.medicos());
        model.addAttribute("seccionActiva", "citas");
        return "citas/registrar";
    }

    @PostMapping("/guardar")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPCIONISTA')")
    public String guardar(@RequestParam Long pacienteId, @RequestParam Long medicoId,
                          @RequestParam Long especialidadId, @RequestParam LocalDate fecha,
                          @RequestParam LocalTime hora) {
        citaService.guardar(new CitaRequest(pacienteId, medicoId, especialidadId, fecha, hora));
        return "redirect:/citas";
    }

    @PostMapping("/atender/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MEDICO')")
    public String atender(@PathVariable Long id, @RequestParam String diagnostico) {
        citaService.marcarAtendida(id, diagnostico);
        return "redirect:/citas";
    }

    @PostMapping("/cancelar/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPCIONISTA')")
    public String cancelar(@PathVariable Long id) {
        citaService.cancelar(id);
        return "redirect:/citas";
    }
}
