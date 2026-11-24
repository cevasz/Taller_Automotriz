package com.usta.taller.models.services;

import com.usta.taller.entities.ModeloEntity;
import com.usta.taller.models.daos.ModeloDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ModeloServiceImpTest {
    private ModeloDao dao;
    private ModeloService servicio;

    @BeforeEach
    void preparar() {
        dao = mock(ModeloDao.class);
        servicio = new ModeloServiceImp(dao);
    }

    @Test
    void creaModeloActivoYRecortaEspacios() {
        servicio.crear(modelo(" Toyota ", " Corolla "));

        ArgumentCaptor<ModeloEntity> captura = ArgumentCaptor.forClass(ModeloEntity.class);
        verify(dao).saveAndFlush(captura.capture());
        ModeloEntity guardado = captura.getValue();
        assertEquals("Toyota", guardado.getMarca());
        assertEquals("Corolla", guardado.getNombre());
        assertTrue(guardado.isActivo());
    }

    @Test
    void rechazaCombinacionDuplicadaAlCrear() {
        when(dao.existsByMarcaAndNombre("Toyota", "Corolla")).thenReturn(true);

        assertThrows(ModeloDuplicadoException.class, () -> servicio.crear(modelo("Toyota", "Corolla")));
        verify(dao, never()).saveAndFlush(any());
    }

    @Test
    void actualizaElRegistroSinCambiarSuEstado() {
        ModeloEntity actual = modelo("Toyota", "Corolla");
        actual.darDeBaja();
        when(dao.findById(1L)).thenReturn(Optional.of(actual));

        servicio.actualizar(1L, modelo("Toyota", "Yaris"));

        verify(dao).existsByMarcaAndNombreAndIdNot("Toyota", "Yaris", 1L);
        verify(dao).saveAndFlush(actual);
        assertEquals("Yaris", actual.getNombre());
        assertFalse(actual.isActivo());
    }

    @Test
    void rechazaAlEditarSiLaCombinacionPerteneceAOtroModelo() {
        ModeloEntity actual = modelo("Toyota", "Corolla");
        when(dao.findById(1L)).thenReturn(Optional.of(actual));
        when(dao.existsByMarcaAndNombreAndIdNot("Toyota", "Yaris", 1L)).thenReturn(true);

        assertThrows(ModeloDuplicadoException.class, () -> servicio.actualizar(1L, modelo("Toyota", "Yaris")));
        assertEquals("Corolla", actual.getNombre());
        verify(dao, never()).saveAndFlush(any());
    }

    @Test
    void darDeBajaConservaElRegistro() {
        ModeloEntity actual = modelo("Toyota", "Corolla");
        when(dao.findById(1L)).thenReturn(Optional.of(actual));

        servicio.darDeBaja(1L);

        assertFalse(actual.isActivo());
        verify(dao, never()).deleteById(1L);
        verify(dao, never()).delete(actual);
    }

    private ModeloEntity modelo(String marca, String nombre) {
        ModeloEntity modelo = new ModeloEntity();
        modelo.setMarca(marca);
        modelo.setNombre(nombre);
        return modelo;
    }
}
