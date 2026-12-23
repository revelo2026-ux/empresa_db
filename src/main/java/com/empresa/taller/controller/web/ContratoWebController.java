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

import com.empresa.taller.entity.Contrato;
import com.empresa.taller.entity.Empleado;
import com.empresa.taller.repository.ContratoRepository;
import com.empresa.taller.repository.EmpleadoRepository;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/contratos")
public class ContratoWebController {

    private final ContratoRepository contratoRepo;
    private final EmpleadoRepository empleadoRepo;

    public ContratoWebController(ContratoRepository contratoRepo, EmpleadoRepository empleadoRepo) {
        this.contratoRepo = contratoRepo;
        this.empleadoRepo = empleadoRepo;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("contratos", contratoRepo.findAll());
        return "contratos/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("contrato", new Contrato());
        model.addAttribute("empleados", empleadoRepo.findByContratoIsNull());
        return "contratos/form";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        Contrato contrato = contratoRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Contrato no encontrado: " + id));
        List<Empleado> disponibles = empleadoRepo.findByContratoIsNull();
        if (contrato.getEmpleado() != null && !disponibles.contains(contrato.getEmpleado())) {
            disponibles.add(contrato.getEmpleado());
        }
        model.addAttribute("contrato", contrato);
        model.addAttribute("empleados", disponibles);
        return "contratos/form";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute Contrato contrato,
                          BindingResult result,
                          @RequestParam(required = false) Long empleadoId,
                          Model model) {
        if (result.hasErrors()) {
            List<Empleado> disponibles = empleadoRepo.findByContratoIsNull();
            if (contrato.getId() != null) {
                contratoRepo.findById(contrato.getId()).ifPresent(c -> {
                    if (c.getEmpleado() != null) disponibles.add(c.getEmpleado());
                });
            }
            model.addAttribute("empleados", disponibles);
            return "contratos/form";
        }

        if (empleadoId != null) {
            contrato.setEmpleado(empleadoRepo.findById(empleadoId).orElse(null));
        } else {
            contrato.setEmpleado(null);
        }
        contratoRepo.save(contrato);
        return "redirect:/contratos";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id) {
        contratoRepo.findById(id).ifPresent(c -> {
            if (c.getEmpleado() != null) c.getEmpleado().setContrato(null);
            contratoRepo.delete(c);
        });
        return "redirect:/contratos";
    }
}
