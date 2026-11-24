package com.usta.taller.models.services;

import com.usta.taller.entities.ModeloEntity;

import java.util.List;

public interface ModeloService {
    List<ModeloEntity> listar();

    ModeloEntity consultar(Long id);

    void crear(ModeloEntity datos);

    void actualizar(Long id, ModeloEntity datos);

    void darDeBaja(Long id);
}
