package com.usta.taller.models.services;

import com.usta.taller.entities.ModeloEntity;
import com.usta.taller.models.daos.ModeloDao;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ModeloServiceImp implements ModeloService {
    private final ModeloDao modeloDao;

    public ModeloServiceImp(ModeloDao modeloDao) {
        this.modeloDao = modeloDao;
    }

    @Override
    public List<ModeloEntity> listar() {
        return modeloDao.findAllByOrderByMarcaAscNombreAsc();
    }

    @Override
    public ModeloEntity consultar(Long id) {
        return modeloDao.findById(id).orElseThrow(ModeloNoEncontradoException::new);
    }

    @Override
    @Transactional
    public void crear(ModeloEntity datos) {
        ModeloEntity modelo = new ModeloEntity();
        copiarDatos(modelo, datos);
        if (modeloDao.existsByMarcaAndNombre(modelo.getMarca(), modelo.getNombre())) {
            throw new ModeloDuplicadoException();
        }
        guardar(modelo);
    }

    @Override
    @Transactional
    public void actualizar(Long id, ModeloEntity datos) {
        ModeloEntity modelo = consultar(id);
        String marca = datos.getMarca().strip();
        String nombre = datos.getNombre().strip();
        if (modeloDao.existsByMarcaAndNombreAndIdNot(marca, nombre, id)) {
            throw new ModeloDuplicadoException();
        }
        copiarDatos(modelo, datos);
        guardar(modelo);
    }

    @Override
    @Transactional
    public void darDeBaja(Long id) {
        consultar(id).darDeBaja();
    }

    private void copiarDatos(ModeloEntity modelo, ModeloEntity datos) {
        modelo.setMarca(datos.getMarca().strip());
        modelo.setNombre(datos.getNombre().strip());
    }

    private void guardar(ModeloEntity modelo) {
        try {
            modeloDao.saveAndFlush(modelo);
        } catch (DataIntegrityViolationException error) {
            if (error.getCause() instanceof ConstraintViolationException constraint
                    && "uq_modelos_marca_nombre".equals(constraint.getConstraintName())) {
                throw new ModeloDuplicadoException();
            }
            throw error;
        }
    }
}
