package com.usta.taller.models.daos;

import com.usta.taller.entities.RolEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RolDao extends JpaRepository<RolEntity, Long> {
    List<RolEntity> findAllByOrderByNombreAsc();
}
