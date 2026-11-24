package com.usta.taller.models.daos;

import com.usta.taller.entities.RepuestoEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RepuestoDao extends JpaRepository<RepuestoEntity, Long> {
    List<RepuestoEntity> findAllByOrderByNombreAsc();

    @Override
    @EntityGraph(attributePaths = "modelos")
    Optional<RepuestoEntity> findById(Long id);

    List<RepuestoEntity> findByActivoTrueAndModelos_IdOrderByNombreAsc(Long modeloId);

    boolean existsByEan(String ean);

    boolean existsByEanAndIdNot(String ean, Long id);
}
