package com.usta.taller.controllers;

import com.usta.taller.entities.ModeloEntity;
import com.usta.taller.models.services.ModeloDuplicadoException;
import com.usta.taller.models.services.ModeloNoEncontradoException;
import com.usta.taller.models.services.ModeloService;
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

@Controller
@RequestMapping("/modelos")
public class ModeloController {
    private final ModeloService servicio;

    public ModeloController(ModeloService servicio) {
        this.servicio = servicio;
    }

    @InitBinder("modelo")
    void camposEditables(WebDataBinder binder) {
        binder.setAllowedFields("nombre", "marca");
    }

    @ModelAttribute("esAdmin")
    boolean esAdmin(HttpServletRequest request) {
        return request.isUserInRole("ADMINISTRADOR");
    }

    @GetMapping
    public String listar(Model vista) {
        vista.addAttribute("modelos", servicio.listar());
        return "modelos/lista";
    }

    @GetMapping("/{id}")
    public String consultar(@PathVariable Long id, Model vista) {
        vista.addAttribute("modelo", servicio.consultar(id));
        return "modelos/detalle";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model vista) {
        vista.addAttribute("modelo", new ModeloEntity());
        return formulario(vista, null);
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model vista) {
        vista.addAttribute("modelo", servicio.consultar(id));
        return formulario(vista, id);
    }

    @PostMapping
    public String crear(@Valid @ModelAttribute("modelo") ModeloEntity modelo,
                        BindingResult errores, Model vista, RedirectAttributes flash) {
        if (errores.hasErrors()) {
            return formulario(vista, null);
        }
        try {
            servicio.crear(modelo);
        } catch (ModeloDuplicadoException error) {
            errores.rejectValue("nombre", "modelo.duplicado", error.getMessage());
            return formulario(vista, null);
        }
        flash.addFlashAttribute("mensaje", "Modelo registrado.");
        return "redirect:/modelos";
    }

    @PostMapping("/{id}/editar")
    public String actualizar(@PathVariable Long id, @Valid @ModelAttribute("modelo") ModeloEntity modelo,
                             BindingResult errores, Model vista, RedirectAttributes flash) {
        if (errores.hasErrors()) {
            return formulario(vista, id);
        }
        try {
            servicio.actualizar(id, modelo);
        } catch (ModeloDuplicadoException error) {
            errores.rejectValue("nombre", "modelo.duplicado", error.getMessage());
            return formulario(vista, id);
        }
        flash.addFlashAttribute("mensaje", "Modelo actualizado.");
        return "redirect:/modelos";
    }

    @PostMapping("/{id}/baja")
    public String darDeBaja(@PathVariable Long id, RedirectAttributes flash) {
        servicio.darDeBaja(id);
        flash.addFlashAttribute("mensaje", "Modelo dado de baja.");
        return "redirect:/modelos";
    }

    @ExceptionHandler(ModeloNoEncontradoException.class)
    public String modeloAusente(ModeloNoEncontradoException error, RedirectAttributes flash) {
        flash.addFlashAttribute("error", error.getMessage());
        return "redirect:/modelos";
    }

    private String formulario(Model vista, Long id) {
        vista.addAttribute("idEdicion", id);
        return "modelos/formulario";
    }
}
