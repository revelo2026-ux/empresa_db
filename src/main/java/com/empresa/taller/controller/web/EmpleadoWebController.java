package com.empresa.taller.controller.web;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.empresa.taller.entity.Empleado;
import com.empresa.taller.entity.Proyecto;
import com.empresa.taller.repository.DepartamentoRepository;
import com.empresa.taller.repository.EmpleadoRepository;
import com.empresa.taller.repository.ProyectoRepository;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/empleados")
public class EmpleadoWebController {

    private final EmpleadoRepository empleadoRepo;
    private final DepartamentoRepository departamentoRepo;
    private final ProyectoRepository proyectoRepo;

    public EmpleadoWebController(EmpleadoRepository empleadoRepo,
                                 DepartamentoRepository departamentoRepo,
                                 ProyectoRepository proyectoRepo) {
        this.empleadoRepo = empleadoRepo;
        this.departamentoRepo = departamentoRepo;
        this.proyectoRepo = proyectoRepo;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("empleados", empleadoRepo.findAllConRelaciones());
        return "empleados/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("empleado", new Empleado());
        model.addAttribute("departamentos", departamentoRepo.findAll());
        model.addAttribute("proyectos", proyectoRepo.findAll());
        return "empleados/form";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        Empleado empleado = empleadoRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Empleado no encontrado: " + id));
        model.addAttribute("empleado", empleado);
        model.addAttribute("departamentos", departamentoRepo.findAll());
        model.addAttribute("proyectos", proyectoRepo.findAll());
        return "empleados/form";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute Empleado empleado,
                          BindingResult result,
                          @RequestParam(required = false) Long departamentoId,
                          @RequestParam(required = false) List<Long> proyectoIds,
                          Model model) {
        if (result.hasErrors()) {
            model.addAttribute("departamentos", departamentoRepo.findAll());
            model.addAttribute("proyectos", proyectoRepo.findAll());
            return "empleados/form";
        }

        if (departamentoId != null) {
            empleado.setDepartamento(departamentoRepo.findById(departamentoId).orElse(null));
        } else {
            empleado.setDepartamento(null);
        }

        Set<Proyecto> seleccionados = new HashSet<>();
        if (proyectoIds != null && !proyectoIds.isEmpty()) {
            seleccionados.addAll(proyectoRepo.findAllById(proyectoIds));
        }
        empleado.setProyectos(seleccionados);

        if (empleado.getId() != null) {
            empleadoRepo.findById(empleado.getId())
                    .ifPresent(existente -> empleado.setContrato(existente.getContrato()));
        }

        empleadoRepo.save(empleado);
        return "redirect:/empleados";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id) {
        empleadoRepo.deleteById(id);
        return "redirect:/empleados";
    }
}
