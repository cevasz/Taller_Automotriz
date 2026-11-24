package com.usta.taller.models.services;

import com.usta.taller.entities.RolEntity;
import com.usta.taller.entities.UsuarioEntity;
import com.usta.taller.models.forms.UsuarioForm;

import java.util.List;

public interface UsuarioService {
    List<UsuarioEntity> listar();
    List<RolEntity> listarRoles();
    UsuarioEntity consultar(Long id);
    void crear(UsuarioForm datos);
    void actualizar(Long id, UsuarioForm datos, String correoActual);
    void darDeBaja(Long id, String correoActual);
}
