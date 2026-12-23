package com.empresa.taller.controller.rest;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.empresa.taller.entity.Empleado;
import com.empresa.taller.repository.DepartamentoRepository;
import com.empresa.taller.repository.EmpleadoRepository;
import com.empresa.taller.repository.ProyectoRepository;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/empleados")
public class EmpleadoRestController {

    private final EmpleadoRepository empleadoRepo;
    private final DepartamentoRepository departamentoRepo;
    private final ProyectoRepository proyectoRepo;

    public EmpleadoRestController(EmpleadoRepository empleadoRepo,
                                  DepartamentoRepository departamentoRepo,
                                  ProyectoRepository proyectoRepo) {
        this.empleadoRepo = empleadoRepo;
        this.departamentoRepo = departamentoRepo;
        this.proyectoRepo = proyectoRepo;
    }

    @GetMapping
    public List<Empleado> listar() {
        return empleadoRepo.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Empleado> obtener(@PathVariable Long id) {
        return empleadoRepo.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Empleado> crear(@Valid @RequestBody Empleado empleado) {
        if (empleado.getDepartamento() != null && empleado.getDepartamento().getId() != null) {
            empleado.setDepartamento(departamentoRepo.findById(empleado.getDepartamento().getId()).orElse(null));
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(empleadoRepo.save(empleado));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Empleado> actualizar(@PathVariable Long id, @Valid @RequestBody Empleado datos) {
        return empleadoRepo.findById(id).map(e -> {
            e.setNombre(datos.getNombre());
            e.setApellido(datos.getApellido());
            e.setCorreo(datos.getCorreo());
            if (datos.getDepartamento() != null && datos.getDepartamento().getId() != null) {
                e.setDepartamento(departamentoRepo.findById(datos.getDepartamento().getId()).orElse(null));
            }
            if (datos.getProyectos() != null) {
                e.getProyectos().clear();
                datos.getProyectos().forEach(p -> {
                    if (p.getId() != null) {
                        proyectoRepo.findById(p.getId()).ifPresent(e.getProyectos()::add);
                    }
                });
            }
            return ResponseEntity.ok(empleadoRepo.save(e));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (!empleadoRepo.existsById(id)) return ResponseEntity.notFound().build();
        empleadoRepo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
