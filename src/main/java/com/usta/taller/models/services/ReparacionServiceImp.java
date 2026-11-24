package com.usta.taller.models.services;

import com.usta.taller.entities.EstadoReparacion;
import com.usta.taller.entities.ReparacionEntity;
import com.usta.taller.entities.UsuarioEntity;
import com.usta.taller.entities.VehiculoEntity;
import com.usta.taller.models.daos.ReparacionDao;
import com.usta.taller.models.daos.UsuarioDao;
import com.usta.taller.models.daos.VehiculoDao;
import com.usta.taller.models.forms.ReparacionForm;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ReparacionServiceImp implements ReparacionService {
    private final ReparacionDao dao;
    private final UsuarioDao usuarios;
    private final VehiculoDao vehiculos;

    public ReparacionServiceImp(ReparacionDao dao, UsuarioDao usuarios, VehiculoDao vehiculos) {
        this.dao = dao;
        this.usuarios = usuarios;
        this.vehiculos = vehiculos;
    }

    @Override
    public List<ReparacionEntity> listar(String correo) {
        UsuarioEntity actor = identificar(correo);
        if (esAdmin(actor)) {
            return dao.findAllByOrderByFechaDescIdDesc();
        }
        return dao.findByMecanico_IdOrderByFechaDescIdDesc(actor.getId());
    }

    @Override
    public List<UsuarioEntity> listarMecanicos() {
        return usuarios.findByActivoTrueAndRol_NombreOrderByApellidoAscNombresAsc("MECANICO");
    }

    @Override
    public ReparacionEntity consultar(Long id, String correo) {
        UsuarioEntity actor = identificar(correo);
        ReparacionEntity reparacion = dao.findById(id).orElseThrow(this::reparacionAusente);
        verificarAcceso(actor, reparacion);
        return reparacion;
    }

    @Override
    @Transactional
    public void crear(ReparacionForm datos, String correo) {
        UsuarioEntity actor = identificar(correo);
        ReparacionEntity reparacion = new ReparacionEntity();
        aplicarDatos(reparacion, datos, actor);
        dao.save(reparacion);
    }

    @Override
    @Transactional
    public void actualizar(Long id, ReparacionForm datos, String correo) {
        UsuarioEntity actor = identificar(correo);
        ReparacionEntity reparacion = dao.buscarParaModificar(id).orElseThrow(this::reparacionAusente);
        verificarAcceso(actor, reparacion);
        aplicarDatos(reparacion, datos, actor);
    }

    @Override
    @Transactional
    public void cambiarEstado(Long id, EstadoReparacion destino, String correo) {
        UsuarioEntity actor = identificar(correo);
        ReparacionEntity reparacion = dao.buscarParaModificar(id).orElseThrow(this::reparacionAusente);
        verificarAcceso(actor, reparacion);
        if (reparacion.getEstado() != EstadoReparacion.EN_PROCESO) {
            throw new CampoInvalidoException("estado", "La reparación ya tiene un estado final.");
        }
        if (destino != EstadoReparacion.TERMINADO && destino != EstadoReparacion.CANCELADO) {
            throw new CampoInvalidoException("estado", "Selecciona Terminado o Cancelado.");
        }
        reparacion.cambiarEstado(destino);
    }

    private void aplicarDatos(ReparacionEntity reparacion, ReparacionForm datos, UsuarioEntity actor) {
        VehiculoEntity vehiculo = vehiculos.findById(datos.vehiculoId()).filter(VehiculoEntity::isActivo)
                .orElseThrow(() -> new CampoInvalidoException("vehiculoId", "Selecciona un vehículo activo."));
        UsuarioEntity mecanico = esAdmin(actor) ? consultarMecanico(datos.mecanicoId()) : actor;
        reparacion.actualizarDatos(datos.fecha(), datos.tipo(), datos.observaciones(), vehiculo, mecanico);
    }

    private UsuarioEntity consultarMecanico(Long id) {
        if (id == null) {
            throw new CampoInvalidoException("mecanicoId", "Selecciona un mecánico.");
        }
        return usuarios.findById(id)
                .filter(UsuarioEntity::isActivo)
                .filter(usuario -> "MECANICO".equals(usuario.getRol().getNombre()))
                .orElseThrow(() -> new CampoInvalidoException("mecanicoId", "Selecciona un usuario activo con rol MECANICO."));
    }

    private UsuarioEntity identificar(String correo) {
        return usuarios.findByGmail(correo)
                .filter(UsuarioEntity::isActivo)
                .filter(usuario -> esAdmin(usuario) || "MECANICO".equals(usuario.getRol().getNombre()))
                .orElseThrow(() -> new AccessDeniedException("La cuenta no tiene acceso a reparaciones."));
    }

    private void verificarAcceso(UsuarioEntity actor, ReparacionEntity reparacion) {
        if (!esAdmin(actor) && !actor.getId().equals(reparacion.getMecanico().getId())) {
            throw new AccessDeniedException("Solo puedes gestionar tus reparaciones.");
        }
    }

    private boolean esAdmin(UsuarioEntity usuario) {
        return "ADMINISTRADOR".equals(usuario.getRol().getNombre());
    }

    private RegistroNoEncontradoException reparacionAusente() {
        return new RegistroNoEncontradoException("La reparación solicitada no existe.");
    }
}
