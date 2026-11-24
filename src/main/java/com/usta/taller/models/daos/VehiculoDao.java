package com.usta.taller.models.daos;

import com.usta.taller.entities.VehiculoEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface VehiculoDao extends JpaRepository<VehiculoEntity, Long> {
    @EntityGraph(attributePaths = "modelo")
    List<VehiculoEntity> findAllByOrderByPlacaAsc();

    @EntityGraph(attributePaths = "modelo")
    Optional<VehiculoEntity> findByPlaca(String placa);

    boolean existsByPlaca(String placa);

    boolean existsByPlacaAndIdNot(String placa, Long id);
}
