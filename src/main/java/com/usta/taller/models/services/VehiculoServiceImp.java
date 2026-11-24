package com.usta.taller.models.services;

import com.usta.taller.entities.VehiculoEntity;
import com.usta.taller.models.daos.VehiculoDao;
import com.usta.taller.models.forms.VehiculoForm;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class VehiculoServiceImp implements VehiculoService {
    private final VehiculoDao dao;
    private final ModeloService modelos;

    public VehiculoServiceImp(VehiculoDao dao, ModeloService modelos) {
        this.dao = dao;
        this.modelos = modelos;
    }

    @Override
    public List<VehiculoEntity> listar() {
        return dao.findAllByOrderByPlacaAsc();
    }

    @Override
    public VehiculoEntity consultar(Long id) {
        return dao.findById(id).orElseThrow(NoEncontrado::new);
    }

    @Override
    public Optional<VehiculoEntity> buscarPorPlaca(String placa) {
        return dao.findByPlaca(validarPlaca(placa));
    }

    @Override
    @Transactional
    public void crear(VehiculoForm datos) {
        String placa = validarPlaca(datos.placa());
        if (dao.existsByPlaca(placa)) {
            throw new PlacaDuplicada();
        }
        guardar(new VehiculoEntity(), datos, placa);
    }

    @Override
    @Transactional
    public void actualizar(Long id, VehiculoForm datos) {
        VehiculoEntity vehiculo = consultar(id);
        String placa = validarPlaca(datos.placa());
        if (dao.existsByPlacaAndIdNot(placa, id)) {
            throw new PlacaDuplicada();
        }
        guardar(vehiculo, datos, placa);
    }

    @Override
    @Transactional
    public void darDeBaja(Long id) {
        consultar(id).darDeBaja();
    }

    private String validarPlaca(String placa) {
        String normalizada = placa == null ? "" : placa.strip().toUpperCase(Locale.ROOT);
        if (!normalizada.matches("[A-Z]{3}-[0-9]{3}")) {
            throw new PlacaInvalida();
        }
        return normalizada;
    }

    private void guardar(VehiculoEntity vehiculo, VehiculoForm datos, String placa) {
        vehiculo.actualizarDatos(placa, datos.colorPlaca(), datos.nombreDueno().strip(),
                datos.documentoDueno().strip(), datos.telefonoDueno().strip(),
                modelos.consultar(datos.modeloId()));
        try {
            dao.saveAndFlush(vehiculo);
        } catch (DataIntegrityViolationException error) {
            if (error.getCause() instanceof ConstraintViolationException constraint
                    && "vehiculos_placa_key".equals(constraint.getConstraintName())) {
                throw new PlacaDuplicada();
            }
            throw error;
        }
    }

    public static class PlacaInvalida extends RuntimeException {
        public PlacaInvalida() {
            super("Usa el formato ABC-123.");
        }
    }

    public static class PlacaDuplicada extends RuntimeException {
        public PlacaDuplicada() {
            super("Ya hay un vehículo registrado con esa placa.");
        }
    }

    public static class NoEncontrado extends RuntimeException {
        public NoEncontrado() {
            super("El vehículo solicitado no existe.");
        }
    }
}
