package com.usta.taller.models.daos;

import com.usta.taller.entities.UsuarioEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface UsuarioDao extends JpaRepository<UsuarioEntity, Long> {
    @EntityGraph(attributePaths = "rol")
    List<UsuarioEntity> findAllByOrderByApellidoAscNombresAsc();

    List<UsuarioEntity> findByActivoTrueAndRol_NombreOrderByApellidoAscNombresAsc(String nombreRol);

    Optional<UsuarioEntity> findByGmail(String gmail);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from UsuarioEntity u where u.id = :id")
    Optional<UsuarioEntity> buscarParaModificar(Long id);

    boolean existsByGmail(String gmail);

    boolean existsByGmailAndIdNot(String gmail, Long id);
}
