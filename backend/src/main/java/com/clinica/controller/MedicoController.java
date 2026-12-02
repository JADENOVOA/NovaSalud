package com.clinica.controller;

import com.clinica.service.UsuarioService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/medicos")
public class MedicoController {

    private final UsuarioService usuarioService;
    public MedicoController(UsuarioService usuarioService) { this.usuarioService = usuarioService; }

    @GetMapping
    public String listar(Model model) {
        var medicos = usuarioService.listarPorRol("MEDICO");

        model.addAttribute("medicos", medicos);
        model.addAttribute("seccionActiva", "medicos");
        return "medicos/listar";
    }
}
