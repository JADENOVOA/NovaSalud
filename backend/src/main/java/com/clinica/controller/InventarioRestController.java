package com.clinica.controller;

import com.clinica.dto.MedicamentoRequest;
import com.clinica.dto.MedicamentoResponse;
import com.clinica.service.InventarioService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/inventario")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('ADMIN')")
@Validated
@Tag(name = "Inventario")
public class InventarioRestController {
    private final InventarioService inventarioService;
    public InventarioRestController(InventarioService inventarioService) { this.inventarioService = inventarioService; }

    @GetMapping
    public List<MedicamentoResponse> listar(@RequestParam(required = false) String nombre,
            @RequestParam(required = false, defaultValue = "false") boolean bajoStock) {
        var items = bajoStock ? inventarioService.listarBajoStock()
                : nombre != null && !nombre.isBlank() ? inventarioService.buscarPorNombre(nombre)
                : inventarioService.listarTodo();
        return items.stream().map(MedicamentoResponse::from).toList();
    }

    @PostMapping
    public ResponseEntity<MedicamentoResponse> registrar(@Valid @RequestBody MedicamentoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(MedicamentoResponse.from(inventarioService.guardar(request)));
    }

    @PutMapping("/{id}/stock")
    public ResponseEntity<MedicamentoResponse> actualizarStock(@PathVariable Long id,
            @Valid @RequestBody StockRequest body) {
        return inventarioService.actualizarStock(id, body.stock()).map(MedicamentoResponse::from)
                .map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        inventarioService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    public record StockRequest(@NotNull @Min(0) Integer stock) { }
}
