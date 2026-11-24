package com.usta.taller.models.services;

import com.usta.taller.entities.ModeloEntity;
import com.usta.taller.entities.RepuestoEntity;
import com.usta.taller.models.daos.RepuestoDao;
import com.usta.taller.models.forms.RepuestoForm;
import com.usta.taller.models.forms.InventarioForm;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class RepuestoServiceImp implements RepuestoService {
    private final RepuestoDao dao;
    private final ModeloService modelos;

    public RepuestoServiceImp(RepuestoDao dao, ModeloService modelos) {
        this.dao = dao;
        this.modelos = modelos;
    }

    @Override
    public List<RepuestoEntity> listar() {
        return dao.findAllByOrderByNombreAsc();
    }

    @Override
    public RepuestoEntity consultar(Long id) {
        return dao.findById(id).orElseThrow(NoEncontrado::new);
    }

    @Override
    public List<RepuestoEntity> buscarCompatibles(Long modeloId) {
        modelos.consultar(modeloId);
        return dao.findByActivoTrueAndModelos_IdOrderByNombreAsc(modeloId);
    }

    @Override
    @Transactional
    public void crear(RepuestoForm datos) {
        if (dao.existsByEan(datos.ean())) {
            throw new EanDuplicado();
        }
        guardar(new RepuestoEntity(), datos);
    }

    @Override
    @Transactional
    public void actualizar(Long id, RepuestoForm datos) {
        RepuestoEntity repuesto = consultar(id);
        if (dao.existsByEanAndIdNot(datos.ean(), id)) {
            throw new EanDuplicado();
        }
        guardar(repuesto, datos);
    }

    @Override
    @Transactional
    public void actualizarInventario(Long id, InventarioForm datos) {
        consultar(id).actualizarInventario(datos.precio(), datos.stock());
    }

    @Override
    @Transactional
    public void darDeBaja(Long id) {
        consultar(id).darDeBaja();
    }

    @Override
    @Transactional
    public void reponer(Long id) {
        consultar(id).reponer();
    }

    private void guardar(RepuestoEntity repuesto, RepuestoForm datos) {
        Set<ModeloEntity> compatibles = new LinkedHashSet<>();
        for (Long id : new LinkedHashSet<>(datos.modeloIds())) {
            compatibles.add(modelos.consultar(id));
        }
        repuesto.actualizarDatos(datos.nombre().strip(), datos.descripcion(), datos.precio(),
                datos.ean(), datos.stock(), datos.imagen(), compatibles);
        try {
            dao.saveAndFlush(repuesto);
        } catch (DataIntegrityViolationException error) {
            if (error.getCause() instanceof ConstraintViolationException constraint
                    && "repuestos_ean_key".equals(constraint.getConstraintName())) {
                throw new EanDuplicado();
            }
            throw error;
        }
    }

    public static class EanDuplicado extends RuntimeException {
        public EanDuplicado() {
            super("Ya hay un repuesto con ese EAN.");
        }
    }

    public static class NoEncontrado extends RuntimeException {
        public NoEncontrado() {
            super("El repuesto solicitado no existe.");
        }
    }
}
