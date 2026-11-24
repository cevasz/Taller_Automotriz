package com.usta.taller.models.services;

import com.usta.taller.entities.VehiculoEntity;
import com.usta.taller.models.forms.VehiculoForm;

import java.util.List;
import java.util.Optional;

public interface VehiculoService {
    List<VehiculoEntity> listar();

    VehiculoEntity consultar(Long id);

    Optional<VehiculoEntity> buscarPorPlaca(String placa);

    void crear(VehiculoForm datos);

    void actualizar(Long id, VehiculoForm datos);

    void darDeBaja(Long id);
}
