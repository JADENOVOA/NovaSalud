package com.clinica.service;

import com.clinica.entity.MedicamentoInsumo;
import com.clinica.repository.MedicamentoInsumoRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class InventarioService {

    private final MedicamentoInsumoRepository inventarioRepo;

    public InventarioService(MedicamentoInsumoRepository inventarioRepo) {
        this.inventarioRepo = inventarioRepo;
    }

    public List<MedicamentoInsumo> listarTodo() {
        return inventarioRepo.findAll();
    }

    public List<MedicamentoInsumo> buscarPorNombre(String nombre) {
        return inventarioRepo.findByNombreContainingIgnoreCase(nombre);
    }

    public List<MedicamentoInsumo> listarBajoStock() {
        return inventarioRepo.findProductosBajoStock();
    }

    public MedicamentoInsumo guardar(MedicamentoInsumo item) {
        return inventarioRepo.save(item);
    }

    public Optional<MedicamentoInsumo> actualizarStock(Long id, Integer nuevoStock) {
        return inventarioRepo.findById(id).map(item -> {
            item.setStock(nuevoStock);
            return inventarioRepo.save(item);
        });
    }

    public void eliminar(Long id) {
        inventarioRepo.deleteById(id);
    }
}