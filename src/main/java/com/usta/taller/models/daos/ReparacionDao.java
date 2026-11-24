package com.usta.taller.models.daos;

import com.usta.taller.entities.ReparacionEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ReparacionDao extends JpaRepository<ReparacionEntity, Long> {
    @EntityGraph(attributePaths = {"vehiculo", "mecanico"})
    List<ReparacionEntity> findAllByOrderByFechaDescIdDesc();

    @EntityGraph(attributePaths = {"vehiculo", "mecanico"})
    List<ReparacionEntity> findByMecanico_IdOrderByFechaDescIdDesc(Long mecanicoId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from ReparacionEntity r where r.id = :id")
    Optional<ReparacionEntity> buscarParaModificar(Long id);
}
