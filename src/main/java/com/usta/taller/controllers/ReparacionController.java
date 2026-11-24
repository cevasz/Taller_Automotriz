package com.usta.taller.controllers;

import com.usta.taller.entities.EstadoReparacion;
import com.usta.taller.entities.TipoReparacion;
import com.usta.taller.entities.VehiculoEntity;
import org.springframework.web.bind.annotation.RequestParam;
import com.usta.taller.models.forms.ReparacionForm;
import com.usta.taller.models.services.CampoInvalidoException;
import com.usta.taller.models.services.RegistroNoEncontradoException;
import com.usta.taller.models.services.ReparacionService;
import com.usta.taller.models.services.VehiculoService;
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
@RequestMapping("/reparaciones")
public class ReparacionController {
    private final ReparacionService servicio;
    private final VehiculoService vehiculos;

    public ReparacionController(ReparacionService servicio, VehiculoService vehiculos) {
        this.servicio = servicio;
        this.vehiculos = vehiculos;
    }

    @InitBinder("reparacion")
    void configurarFormulario(WebDataBinder binder) {
        binder.setDeclarativeBinding(true);
    }

    @ModelAttribute("esAdmin")
    boolean esAdmin(HttpServletRequest solicitud) {
        return solicitud.isUserInRole("ADMINISTRADOR");
    }

    @GetMapping
    public String listar(Model vista, Principal sesion) {
        vista.addAttribute("reparaciones", servicio.listar(sesion.getName()));
        return "reparaciones/lista";
    }

    @GetMapping("/{id}")
    public String consultar(@PathVariable Long id, Model vista, Principal sesion) {
        vista.addAttribute("reparacion", servicio.consultar(id, sesion.getName()));
        return "reparaciones/detalle";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model vista) {
        vista.addAttribute("reparacion", new ReparacionForm(null, null, null, null, null));
        return formulario(vista, null);
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model vista, Principal sesion) {
        vista.addAttribute("reparacion", ReparacionForm.desde(servicio.consultar(id, sesion.getName())));
        return formulario(vista, id);
    }

    @PostMapping
    public String crear(@Valid @ModelAttribute("reparacion") ReparacionForm datos, BindingResult errores,
                        Model vista, RedirectAttributes flash, Principal sesion) {
        if (errores.hasErrors()) {
            return formulario(vista, null);
        }
        try {
            servicio.crear(datos, sesion.getName());
        } catch (CampoInvalidoException error) {
            errores.rejectValue(error.getCampo(), "reparacion.invalido", error.getMessage());
            return formulario(vista, null);
        }
        flash.addFlashAttribute("mensaje", "Reparación registrada.");
        return "redirect:/reparaciones";
    }

    @PostMapping("/{id}/editar")
    public String actualizar(@PathVariable Long id, @Valid @ModelAttribute("reparacion") ReparacionForm datos,
                             BindingResult errores, Model vista, RedirectAttributes flash, Principal sesion) {
        if (errores.hasErrors()) {
            return formulario(vista, id);
        }
        try {
            servicio.actualizar(id, datos, sesion.getName());
        } catch (CampoInvalidoException error) {
            errores.rejectValue(error.getCampo(), "reparacion.invalido", error.getMessage());
            return formulario(vista, id);
        }
        flash.addFlashAttribute("mensaje", "Reparación actualizada.");
        return "redirect:/reparaciones";
    }

    @PostMapping("/{id}/estado")
    public String cambiarEstado(@PathVariable Long id, @RequestParam EstadoReparacion estado,
                                Principal sesion, RedirectAttributes flash) {
        try {
            servicio.cambiarEstado(id, estado, sesion.getName());
            flash.addFlashAttribute("mensaje", "Estado de la reparación actualizado.");
        } catch (CampoInvalidoException error) {
            flash.addFlashAttribute("error", error.getMessage());
        }
        return "redirect:/reparaciones/" + id;
    }

    @ExceptionHandler(RegistroNoEncontradoException.class)
    public String registroAusente(RegistroNoEncontradoException error, RedirectAttributes flash) {
        flash.addFlashAttribute("error", error.getMessage());
        return "redirect:/reparaciones";
    }

    private String formulario(Model vista, Long id) {
        vista.addAttribute("idEdicion", id);
        vista.addAttribute("vehiculos", vehiculos.listar().stream().filter(VehiculoEntity::isActivo).toList());
        vista.addAttribute("mecanicos", servicio.listarMecanicos());
        vista.addAttribute("tipos", TipoReparacion.values());
        return "reparaciones/formulario";
    }
}
