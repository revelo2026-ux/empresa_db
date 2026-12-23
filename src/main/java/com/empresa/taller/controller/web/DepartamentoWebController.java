package com.empresa.taller.controller.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.empresa.taller.entity.Departamento;
import com.empresa.taller.repository.DepartamentoRepository;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/departamentos")
public class DepartamentoWebController {

    private final DepartamentoRepository repository;

    public DepartamentoWebController(DepartamentoRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("departamentos", repository.findAll());
        return "departamentos/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("departamento", new Departamento());
        return "departamentos/form";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        Departamento departamento = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Departamento no encontrado: " + id));
        model.addAttribute("departamento", departamento);
        return "departamentos/form";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute Departamento departamento, BindingResult result) {
        if (result.hasErrors()) {
            return "departamentos/form";
        }
        repository.save(departamento);
        return "redirect:/departamentos";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id) {
        repository.findById(id).ifPresent(d -> {
            d.getEmpleados().forEach(e -> e.setDepartamento(null));
            repository.delete(d);
        });
        return "redirect:/departamentos";
    }
}
