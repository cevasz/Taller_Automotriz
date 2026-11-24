package com.usta.taller.models.daos;

import com.usta.taller.entities.ModeloEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ModeloDao extends JpaRepository<ModeloEntity, Long> {
    List<ModeloEntity> findAllByOrderByMarcaAscNombreAsc();

    boolean existsByMarcaAndNombre(String marca, String nombre);

    boolean existsByMarcaAndNombreAndIdNot(String marca, String nombre, Long id);
}
