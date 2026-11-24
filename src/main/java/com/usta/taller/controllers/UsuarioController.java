package com.usta.taller.controllers;

import com.usta.taller.models.forms.UsuarioForm;
import com.usta.taller.models.services.CampoInvalidoException;
import com.usta.taller.models.services.RegistroNoEncontradoException;
import com.usta.taller.models.services.UsuarioService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequestMapping("/usuarios")
public class UsuarioController {
    private final UsuarioService servicio;

    public UsuarioController(UsuarioService servicio) {
        this.servicio = servicio;
    }

    @InitBinder("usuario")
    void configurarFormulario(WebDataBinder binder) {
        binder.setDeclarativeBinding(true);
    }

    @ModelAttribute("esAdmin")
    boolean esAdmin(HttpServletRequest solicitud) {
        return solicitud.isUserInRole("ADMINISTRADOR");
    }

    @GetMapping
    public String listar(Model vista) {
        vista.addAttribute("usuarios", servicio.listar());
        return "usuarios/lista";
    }

    @GetMapping("/{id}")
    public String consultar(@PathVariable Long id, Model vista) {
        vista.addAttribute("usuario", servicio.consultar(id));
        return "usuarios/detalle";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model vista) {
        vista.addAttribute("usuario", new UsuarioForm(null, null, null, null, null, null));
        return formulario(vista, null);
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model vista) {
        vista.addAttribute("usuario", UsuarioForm.desde(servicio.consultar(id)));
        return formulario(vista, id);
    }

    @PostMapping
    public String crear(@Valid @ModelAttribute("usuario") UsuarioForm datos, BindingResult errores,
                        Model vista, RedirectAttributes flash) {
        if (errores.hasErrors()) {
            return formulario(vista, null);
        }
        try {
            servicio.crear(datos);
        } catch (CampoInvalidoException error) {
            errores.rejectValue(error.getCampo(), "usuario.invalido", error.getMessage());
            return formulario(vista, null);
        }
        flash.addFlashAttribute("mensaje", "Cuenta registrada.");
        return "redirect:/usuarios";
    }

    @PostMapping("/{id}/editar")
    public String actualizar(@PathVariable Long id, @Valid @ModelAttribute("usuario") UsuarioForm datos,
                             BindingResult errores, Model vista, RedirectAttributes flash, Principal sesion) {
        if (errores.hasErrors()) {
            return formulario(vista, id);
        }
        try {
            servicio.actualizar(id, datos, sesion.getName());
        } catch (CampoInvalidoException error) {
            errores.rejectValue(error.getCampo(), "usuario.invalido", error.getMessage());
            return formulario(vista, id);
        }
        flash.addFlashAttribute("mensaje", "Cuenta actualizada.");
        return "redirect:/usuarios";
    }

    @PostMapping("/{id}/baja")
    public String darDeBaja(@PathVariable Long id, Principal sesion, RedirectAttributes flash) {
        try {
            servicio.darDeBaja(id, sesion.getName());
            flash.addFlashAttribute("mensaje", "Cuenta dada de baja.");
        } catch (CampoInvalidoException error) {
            flash.addFlashAttribute("error", error.getMessage());
        }
        return "redirect:/usuarios";
    }

    @ExceptionHandler(RegistroNoEncontradoException.class)
    public String registroAusente(RegistroNoEncontradoException error, RedirectAttributes flash) {
        flash.addFlashAttribute("error", error.getMessage());
        return "redirect:/usuarios";
    }

    private String formulario(Model vista, Long id) {
        vista.addAttribute("idEdicion", id);
        vista.addAttribute("roles", servicio.listarRoles());
        return "usuarios/formulario";
    }
}
