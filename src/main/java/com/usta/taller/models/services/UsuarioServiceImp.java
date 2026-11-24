package com.usta.taller.models.services;

import com.usta.taller.entities.RolEntity;
import com.usta.taller.entities.UsuarioEntity;
import com.usta.taller.models.daos.RolDao;
import com.usta.taller.models.daos.UsuarioDao;
import com.usta.taller.models.forms.UsuarioForm;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

@Service
@Transactional(readOnly = true)
public class UsuarioServiceImp implements UsuarioService {
    private final UsuarioDao dao;
    private final RolDao roles;
    private final PasswordEncoder encoder;

    public UsuarioServiceImp(UsuarioDao dao, RolDao roles, PasswordEncoder encoder) {
        this.dao = dao;
        this.roles = roles;
        this.encoder = encoder;
    }

    @Override
    public List<UsuarioEntity> listar() {
        return dao.findAllByOrderByApellidoAscNombresAsc();
    }

    @Override
    public List<RolEntity> listarRoles() {
        return roles.findAllByOrderByNombreAsc();
    }

    @Override
    public UsuarioEntity consultar(Long id) {
        return dao.findById(id).orElseThrow(this::usuarioAusente);
    }

    @Override
    @Transactional
    public void crear(UsuarioForm datos) {
        String correo = normalizarCorreo(datos.gmail());
        if (dao.existsByGmail(correo)) {
            throw correoDuplicado();
        }
        if (datos.clave() == null || datos.clave().isBlank()) {
            throw new CampoInvalidoException("clave", "Escribe la contraseña inicial.");
        }
        guardar(new UsuarioEntity(), datos, correo, consultarRol(datos.rolId()));
    }

    @Override
    @Transactional
    public void actualizar(Long id, UsuarioForm datos, String correoActual) {
        UsuarioEntity usuario = dao.buscarParaModificar(id).orElseThrow(this::usuarioAusente);
        String correo = normalizarCorreo(datos.gmail());
        RolEntity rol = consultarRol(datos.rolId());
        if (usuario.getGmail().equals(correoActual)) {
            if (!usuario.getGmail().equals(correo)) {
                throw new CampoInvalidoException("gmail", "Otra cuenta administradora debe cambiar el correo de esta sesión.");
            }
            if (!usuario.getRol().getId().equals(rol.getId())) {
                throw new CampoInvalidoException("rolId", "Otra cuenta administradora debe cambiar tu rol.");
            }
        }
        if (dao.existsByGmailAndIdNot(correo, id)) {
            throw correoDuplicado();
        }
        guardar(usuario, datos, correo, rol);
    }

    @Override
    @Transactional
    public void darDeBaja(Long id, String correoActual) {
        UsuarioEntity usuario = dao.buscarParaModificar(id).orElseThrow(this::usuarioAusente);
        if (usuario.getGmail().equals(correoActual)) {
            throw new CampoInvalidoException("gmail", "Otra cuenta administradora debe dar de baja tu cuenta.");
        }
        usuario.darDeBaja();
    }

    private RolEntity consultarRol(Long id) {
        return roles.findById(id).orElseThrow(() -> new CampoInvalidoException("rolId", "Selecciona un rol registrado."));
    }

    private void guardar(UsuarioEntity usuario, UsuarioForm datos, String correo, RolEntity rol) {
        String clave = datos.clave();
        if (clave != null && !clave.isEmpty()) {
            if (clave.isBlank() || clave.getBytes(StandardCharsets.UTF_8).length > 72) {
                throw new CampoInvalidoException("clave", "Escribe una contraseña de hasta 72 bytes que incluya caracteres distintos de espacios.");
            }
            usuario.actualizarClave(encoder.encode(clave));
        }
        usuario.actualizarDatos(datos.nombres().strip(), datos.apellido().strip(), datos.telefono().strip(), correo, rol);
        try {
            dao.saveAndFlush(usuario);
        } catch (DataIntegrityViolationException error) {
            if (error.getCause() instanceof ConstraintViolationException constraint
                    && "usuarios_gmail_key".equals(constraint.getConstraintName())) {
                throw correoDuplicado();
            }
            throw error;
        }
    }

    private String normalizarCorreo(String valor) {
        return valor.strip().toLowerCase(Locale.ROOT);
    }

    private CampoInvalidoException correoDuplicado() {
        return new CampoInvalidoException("gmail", "Ya existe una cuenta con ese correo.");
    }

    private RegistroNoEncontradoException usuarioAusente() {
        return new RegistroNoEncontradoException("La cuenta solicitada no existe.");
    }
}
