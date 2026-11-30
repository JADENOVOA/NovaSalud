package com.clinica.repository;

import com.clinica.entity.MedicamentoInsumo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface MedicamentoInsumoRepository extends JpaRepository<MedicamentoInsumo, Long> {
    List<MedicamentoInsumo> findByNombreContainingIgnoreCase(String nombre);
    List<MedicamentoInsumo> findByCategoriaIgnoreCase(String categoria);

    @Query("SELECT m FROM MedicamentoInsumo m WHERE m.stock <= m.stockMinimo")
    List<MedicamentoInsumo> findProductosBajoStock();
}