package com.empresa.taller.controller.web;

import java.util.List;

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
import com.empresa.taller.repository.EmpleadoRepository;
import com.empresa.taller.repository.ProyectoRepository;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/proyectos")
public class ProyectoWebController {

    private final ProyectoRepository proyectoRepo;
    private final EmpleadoRepository empleadoRepo;

    public ProyectoWebController(ProyectoRepository proyectoRepo, EmpleadoRepository empleadoRepo) {
        this.proyectoRepo = proyectoRepo;
        this.empleadoRepo = empleadoRepo;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("proyectos", proyectoRepo.findAll());
        return "proyectos/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("proyecto", new Proyecto());
        model.addAttribute("empleados", empleadoRepo.findAll());
        return "proyectos/form";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        Proyecto proyecto = proyectoRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Proyecto no encontrado: " + id));
        model.addAttribute("proyecto", proyecto);
        model.addAttribute("empleados", empleadoRepo.findAll());
        return "proyectos/form";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute Proyecto proyecto,
                          BindingResult result,
                          @RequestParam(required = false) List<Long> empleadoIds,
                          Model model) {
        if (result.hasErrors()) {
            model.addAttribute("empleados", empleadoRepo.findAll());
            return "proyectos/form";
        }

        Proyecto guardado = proyectoRepo.save(proyecto);

        List<Empleado> todos = empleadoRepo.findAll();
        for (Empleado e : todos) {
            boolean debeEstar = empleadoIds != null && empleadoIds.contains(e.getId());
            if (debeEstar && !e.getProyectos().contains(guardado)) {
                e.getProyectos().add(guardado);
                empleadoRepo.save(e);
            } else if (!debeEstar && e.getProyectos().contains(guardado)) {
                e.getProyectos().remove(guardado);
                empleadoRepo.save(e);
            }
        }
        return "redirect:/proyectos";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id) {
        proyectoRepo.findById(id).ifPresent(p -> {
            for (Empleado e : p.getEmpleados()) {
                e.getProyectos().remove(p);
                empleadoRepo.save(e);
            }
            proyectoRepo.delete(p);
        });
        return "redirect:/proyectos";
    }
}
