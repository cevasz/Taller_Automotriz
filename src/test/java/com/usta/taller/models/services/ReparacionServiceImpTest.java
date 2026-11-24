package com.usta.taller.models.services;

import com.usta.taller.entities.EstadoReparacion;
import com.usta.taller.entities.ReparacionEntity;
import com.usta.taller.entities.RolEntity;
import com.usta.taller.entities.TipoReparacion;
import com.usta.taller.entities.UsuarioEntity;
import com.usta.taller.entities.VehiculoEntity;
import com.usta.taller.models.daos.ReparacionDao;
import com.usta.taller.models.daos.UsuarioDao;
import com.usta.taller.models.daos.VehiculoDao;
import com.usta.taller.models.forms.ReparacionForm;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.access.AccessDeniedException;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ReparacionServiceImpTest {
    private final ReparacionDao reparaciones = mock(ReparacionDao.class);
    private final UsuarioDao usuarios = mock(UsuarioDao.class);
    private final VehiculoDao vehiculos = mock(VehiculoDao.class);
    private final ReparacionService servicio = new ReparacionServiceImp(reparaciones, usuarios, vehiculos);
    private final UsuarioEntity mecanico = mecanico(1L);
    private final VehiculoEntity vehiculo = new VehiculoEntity();
    private final ReparacionForm datos = new ReparacionForm(
            LocalDate.of(2026, 11, 23), TipoReparacion.REVISION, null, 7L, 2L);

    @BeforeEach
    void preparar() {
        when(usuarios.findByGmail("mecanico@ejemplo.com")).thenReturn(Optional.of(mecanico));
        when(vehiculos.findById(7L)).thenReturn(Optional.of(vehiculo));
    }

    @Test
    void registraConEstadoInicialYConMecanicoDeLaSesion() {
        servicio.crear(datos, "mecanico@ejemplo.com");

        ArgumentCaptor<ReparacionEntity> captura = ArgumentCaptor.forClass(ReparacionEntity.class);
        verify(reparaciones).save(captura.capture());
        assertEquals(EstadoReparacion.EN_PROCESO, captura.getValue().getEstado());
        assertSame(mecanico, captura.getValue().getMecanico());
    }

    @Test
    void rechazaVehiculoDadoDeBaja() {
        vehiculo.darDeBaja();

        CampoInvalidoException error = assertThrows(CampoInvalidoException.class,
                () -> servicio.crear(datos, "mecanico@ejemplo.com"));

        assertEquals("vehiculoId", error.getCampo());
    }

    @Test
    void impideEditarReparacionDeOtroMecanico() {
        prepararReparacion(mecanico(2L));

        assertThrows(AccessDeniedException.class,
                () -> servicio.actualizar(3L, datos, "mecanico@ejemplo.com"));
    }

    @Test
    void permiteCerrarUnaReparacionUnaSolaVez() {
        ReparacionEntity reparacion = prepararReparacion(mecanico);

        servicio.cambiarEstado(3L, EstadoReparacion.TERMINADO, "mecanico@ejemplo.com");
        assertEquals(EstadoReparacion.TERMINADO, reparacion.getEstado());
        assertThrows(CampoInvalidoException.class,
                () -> servicio.cambiarEstado(3L, EstadoReparacion.CANCELADO, "mecanico@ejemplo.com"));
    }

    private ReparacionEntity prepararReparacion(UsuarioEntity responsable) {
        ReparacionEntity reparacion = new ReparacionEntity();
        reparacion.actualizarDatos(datos.fecha(), datos.tipo(), null, vehiculo, responsable);
        when(reparaciones.buscarParaModificar(3L)).thenReturn(Optional.of(reparacion));
        return reparacion;
    }

    private static UsuarioEntity mecanico(Long id) {
        UsuarioEntity usuario = mock(UsuarioEntity.class);
        RolEntity rol = mock(RolEntity.class);
        when(usuario.isActivo()).thenReturn(true);
        when(usuario.getId()).thenReturn(id);
        when(usuario.getRol()).thenReturn(rol);
        when(rol.getNombre()).thenReturn("MECANICO");
        return usuario;
    }
}
