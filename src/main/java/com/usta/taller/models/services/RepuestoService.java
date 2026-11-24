package com.usta.taller.models.services;

import com.usta.taller.entities.RepuestoEntity;
import com.usta.taller.models.forms.RepuestoForm;
import com.usta.taller.models.forms.InventarioForm;

import java.util.List;

public interface RepuestoService {
    List<RepuestoEntity> listar();

    RepuestoEntity consultar(Long id);

    List<RepuestoEntity> buscarCompatibles(Long modeloId);

    void crear(RepuestoForm datos);

    void actualizar(Long id, RepuestoForm datos);

    void actualizarInventario(Long id, InventarioForm datos);

    void darDeBaja(Long id);

    void reponer(Long id);
}
