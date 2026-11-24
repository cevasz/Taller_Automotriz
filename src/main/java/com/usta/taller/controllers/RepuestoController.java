package com.usta.taller.controllers;

import com.usta.taller.models.forms.RepuestoForm;
import com.usta.taller.models.forms.InventarioForm;
import com.usta.taller.models.services.RepuestoService;
import com.usta.taller.models.services.RepuestoServiceImp;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/repuestos")
public class RepuestoController {
    private final RepuestoService servicio;

    private final ModeloService modelos;

    public RepuestoController(RepuestoService servicio, ModeloService modelos) {
        this.servicio = servicio;
        this.modelos = modelos;
    }

    @InitBinder({"repuesto", "inventario"})
    void configurarFormulario(WebDataBinder binder) {
        binder.setDeclarativeBinding(true);
    }

    @ModelAttribute("esAdmin")
    boolean esAdmin(HttpServletRequest request) {
        return request.isUserInRole("ADMINISTRADOR");
    }

    @GetMapping
    public String listar(@RequestParam(required = false) Long editar, HttpServletRequest request, Model vista) {
        if (editar != null && esAdmin(request)) {
            var repuesto = servicio.consultar(editar);
            vista.addAttribute("inventario", new InventarioForm(repuesto.getPrecio(), repuesto.getStock()));
            vista.addAttribute("idInventario", editar);
        }
        vista.addAttribute("repuestos", servicio.listar());
        return "repuestos/lista";
    }

    @GetMapping("/{id}")
    public String consultar(@PathVariable Long id, Model vista) {
        vista.addAttribute("repuesto", servicio.consultar(id));
        return "repuestos/detalle";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model vista) {
        vista.addAttribute("repuesto", new RepuestoForm(null, null, null, null, null, null, List.of()));
        return formulario(vista, null);
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model vista) {
        vista.addAttribute("repuesto", RepuestoForm.desde(servicio.consultar(id)));
        return formulario(vista, id);
    }

    @PostMapping
    public String crear(@Valid @ModelAttribute("repuesto") RepuestoForm repuesto,
                        BindingResult errores, Model vista, RedirectAttributes flash) {
        if (errores.hasErrors()) {
            return formulario(vista, null);
        }
        try {
            servicio.crear(repuesto);
        } catch (RepuestoServiceImp.EanDuplicado error) {
            errores.rejectValue("ean", "repuesto.ean", error.getMessage());
            return formulario(vista, null);
        } catch (ModeloNoEncontradoException error) {
            errores.rejectValue("modeloIds", "repuesto.modelo", error.getMessage());
            return formulario(vista, null);
        }
        flash.addFlashAttribute("mensaje", "Repuesto registrado.");
        return "redirect:/repuestos";
    }

    @PostMapping("/{id}/editar")
    public String actualizar(@PathVariable Long id, @Valid @ModelAttribute("repuesto") RepuestoForm repuesto,
                             BindingResult errores, Model vista, RedirectAttributes flash) {
        if (errores.hasErrors()) {
            return formulario(vista, id);
        }
        try {
            servicio.actualizar(id, repuesto);
        } catch (RepuestoServiceImp.EanDuplicado error) {
            errores.rejectValue("ean", "repuesto.ean", error.getMessage());
            return formulario(vista, id);
        } catch (ModeloNoEncontradoException error) {
            errores.rejectValue("modeloIds", "repuesto.modelo", error.getMessage());
            return formulario(vista, id);
        }
        flash.addFlashAttribute("mensaje", "Repuesto actualizado.");
        return "redirect:/repuestos";
    }

    @PostMapping("/{id}/inventario")
    public String actualizarInventario(@PathVariable Long id,
                                       @Valid @ModelAttribute("inventario") InventarioForm datos,
                                       BindingResult errores, Model vista, RedirectAttributes flash) {
        if (errores.hasErrors()) {
            servicio.consultar(id);
            vista.addAttribute("idInventario", id);
            vista.addAttribute("repuestos", servicio.listar());
            return "repuestos/lista";
        }
        servicio.actualizarInventario(id, datos);
        flash.addFlashAttribute("mensaje", "Inventario actualizado.");
        return "redirect:/repuestos#repuesto-" + id;
    }

    @PostMapping("/{id}/baja")
    public String darDeBaja(@PathVariable Long id, RedirectAttributes flash) {
        servicio.darDeBaja(id);
        flash.addFlashAttribute("mensaje", "Repuesto dado de baja.");
        return "redirect:/repuestos";
    }

    @PostMapping("/{id}/reponer")
    public String reponer(@PathVariable Long id, RedirectAttributes flash) {
        servicio.reponer(id);
        flash.addFlashAttribute("mensaje", "Repuesto reactivado.");
        return "redirect:/repuestos";
    }

    @ExceptionHandler(RepuestoServiceImp.NoEncontrado.class)
    public String repuestoAusente(RepuestoServiceImp.NoEncontrado error, RedirectAttributes flash) {
        flash.addFlashAttribute("error", error.getMessage());
        return "redirect:/repuestos";
    }

    @GetMapping("/buscar")
    public String buscar(@RequestParam(required = false) Long modeloId, Model vista) {
        vista.addAttribute("modelos", modelos.listar());
        vista.addAttribute("modeloId", modeloId);
        if (modeloId != null) {
            try {
                vista.addAttribute("resultados", servicio.buscarCompatibles(modeloId));
            } catch (ModeloNoEncontradoException error) {
                vista.addAttribute("error", error.getMessage());
            }
        }
        return "repuestos/busqueda";
    }

    private String formulario(Model vista, Long id) {
        vista.addAttribute("idEdicion", id);
        vista.addAttribute("modelos", modelos.listar());
        return "repuestos/formulario";
    }
}
