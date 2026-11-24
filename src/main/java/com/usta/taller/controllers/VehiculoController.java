package com.usta.taller.controllers;

import com.usta.taller.entities.ColorPlaca;
import com.usta.taller.models.forms.VehiculoForm;
import com.usta.taller.models.services.VehiculoService;
import com.usta.taller.models.services.VehiculoServiceImp;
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

@Controller
@RequestMapping("/vehiculos")
public class VehiculoController {
    private final VehiculoService servicio;

    private final ModeloService modelos;

    public VehiculoController(VehiculoService servicio, ModeloService modelos) {
        this.servicio = servicio;
        this.modelos = modelos;
    }

    @InitBinder("vehiculo")
    void configurarFormulario(WebDataBinder binder) {
        binder.setDeclarativeBinding(true);
    }

    @ModelAttribute("esAdmin")
    boolean esAdmin(HttpServletRequest request) {
        return request.isUserInRole("ADMINISTRADOR");
    }

    @GetMapping
    public String listar(Model vista) {
        vista.addAttribute("vehiculos", servicio.listar());
        return "vehiculos/lista";
    }

    @GetMapping("/{id}")
    public String consultar(@PathVariable Long id, Model vista) {
        vista.addAttribute("vehiculo", servicio.consultar(id));
        return "vehiculos/detalle";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model vista) {
        vista.addAttribute("vehiculo", new VehiculoForm(null, null, null, null, null, null));
        return formulario(vista, null);
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model vista) {
        vista.addAttribute("vehiculo", VehiculoForm.desde(servicio.consultar(id)));
        return formulario(vista, id);
    }

    @PostMapping
    public String crear(@Valid @ModelAttribute("vehiculo") VehiculoForm vehiculo,
                        BindingResult errores, Model vista, RedirectAttributes flash) {
        if (errores.hasErrors()) {
            return formulario(vista, null);
        }
        try {
            servicio.crear(vehiculo);
        } catch (VehiculoServiceImp.PlacaDuplicada | VehiculoServiceImp.PlacaInvalida error) {
            errores.rejectValue("placa", "vehiculo.placa", error.getMessage());
            return formulario(vista, null);
        } catch (ModeloNoEncontradoException error) {
            errores.rejectValue("modeloId", "vehiculo.modelo", error.getMessage());
            return formulario(vista, null);
        }
        flash.addFlashAttribute("mensaje", "Vehículo registrado.");
        return "redirect:/vehiculos";
    }

    @PostMapping("/{id}/editar")
    public String actualizar(@PathVariable Long id, @Valid @ModelAttribute("vehiculo") VehiculoForm vehiculo,
                             BindingResult errores, Model vista, RedirectAttributes flash) {
        if (errores.hasErrors()) {
            return formulario(vista, id);
        }
        try {
            servicio.actualizar(id, vehiculo);
        } catch (VehiculoServiceImp.PlacaDuplicada | VehiculoServiceImp.PlacaInvalida error) {
            errores.rejectValue("placa", "vehiculo.placa", error.getMessage());
            return formulario(vista, id);
        } catch (ModeloNoEncontradoException error) {
            errores.rejectValue("modeloId", "vehiculo.modelo", error.getMessage());
            return formulario(vista, id);
        }
        flash.addFlashAttribute("mensaje", "Vehículo actualizado.");
        return "redirect:/vehiculos";
    }

    @PostMapping("/{id}/baja")
    public String darDeBaja(@PathVariable Long id, RedirectAttributes flash) {
        servicio.darDeBaja(id);
        flash.addFlashAttribute("mensaje", "Vehículo dado de baja.");
        return "redirect:/vehiculos";
    }

    @ExceptionHandler(VehiculoServiceImp.NoEncontrado.class)
    public String vehiculoAusente(VehiculoServiceImp.NoEncontrado error, RedirectAttributes flash) {
        flash.addFlashAttribute("error", error.getMessage());
        return "redirect:/vehiculos";
    }

    @GetMapping("/buscar")
    public String buscar(@RequestParam(required = false) String placa, Model vista) {
        vista.addAttribute("placa", placa);
        if (placa != null) {
            try {
                servicio.buscarPorPlaca(placa).ifPresentOrElse(
                        vehiculo -> vista.addAttribute("resultado", vehiculo),
                        () -> vista.addAttribute("error", "Placa no registrada."));
            } catch (VehiculoServiceImp.PlacaInvalida error) {
                vista.addAttribute("error", error.getMessage());
            }
        }
        return "vehiculos/busqueda";
    }

    private String formulario(Model vista, Long id) {
        vista.addAttribute("idEdicion", id);
        vista.addAttribute("modelos", modelos.listar());
        vista.addAttribute("colores", ColorPlaca.values());
        return "vehiculos/formulario";
    }
}
