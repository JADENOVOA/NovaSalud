package com.clinica.controller;

import com.clinica.entity.MedicamentoInsumo;
import com.clinica.service.InventarioService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/inventario")
@CrossOrigin(origins = "*")
public class InventarioRestController {

    private final InventarioService inventarioService;

    public InventarioRestController(InventarioService inventarioService) {
        this.inventarioService = inventarioService;
    }

    // RF-13: Consultar inventario (todo, por nombre o alerta de bajo stock)
    @GetMapping
    public List<MedicamentoInsumo> listar(@RequestParam(required = false) String nombre,
                                          @RequestParam(required = false, defaultValue = "false") boolean bajoStock) {
        if (bajoStock) {
            return inventarioService.listarBajoStock();
        }
        if (nombre != null && !nombre.isBlank()) {
            return inventarioService.buscarPorNombre(nombre);
        }
        return inventarioService.listarTodo();
    }

    // RF-12: Registrar medicamento o insumo
    @PostMapping
    public ResponseEntity<MedicamentoInsumo> registrar(@Valid @RequestBody MedicamentoInsumo item) {
        return ResponseEntity.ok(inventarioService.guardar(item));
    }

    @PutMapping("/{id}/stock")
    public ResponseEntity<?> actualizarStock(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        return inventarioService.actualizarStock(id, body.get("stock"))
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable Long id) {
        inventarioService.eliminar(id);
        return ResponseEntity.ok().build();
    }
}