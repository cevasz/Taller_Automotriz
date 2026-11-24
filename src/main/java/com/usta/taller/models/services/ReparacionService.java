package com.usta.taller.models.services;

import com.usta.taller.entities.EstadoReparacion;
import com.usta.taller.entities.ReparacionEntity;
import com.usta.taller.entities.UsuarioEntity;
import com.usta.taller.models.forms.ReparacionForm;

import java.util.List;

public interface ReparacionService {
    List<ReparacionEntity> listar(String correo);
    List<UsuarioEntity> listarMecanicos();
    ReparacionEntity consultar(Long id, String correo);
    void crear(ReparacionForm datos, String correo);
    void actualizar(Long id, ReparacionForm datos, String correo);
    void cambiarEstado(Long id, EstadoReparacion destino, String correo);
}
