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

import com.empresa.taller.entity.Contrato;
import com.empresa.taller.repository.ContratoRepository;
import com.empresa.taller.repository.EmpleadoRepository;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/contratos")
public class ContratoRestController {

    private final ContratoRepository contratoRepo;
    private final EmpleadoRepository empleadoRepo;

    public ContratoRestController(ContratoRepository contratoRepo, EmpleadoRepository empleadoRepo) {
        this.contratoRepo = contratoRepo;
        this.empleadoRepo = empleadoRepo;
    }

    @GetMapping
    public List<Contrato> listar() {
        return contratoRepo.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Contrato> obtener(@PathVariable Long id) {
        return contratoRepo.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Contrato> crear(@Valid @RequestBody Contrato contrato) {
        if (contrato.getEmpleado() != null && contrato.getEmpleado().getId() != null) {
            contrato.setEmpleado(empleadoRepo.findById(contrato.getEmpleado().getId()).orElse(null));
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(contratoRepo.save(contrato));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Contrato> actualizar(@PathVariable Long id, @Valid @RequestBody Contrato datos) {
        return contratoRepo.findById(id).map(c -> {
            c.setCargo(datos.getCargo());
            c.setTipoContrato(datos.getTipoContrato());
            c.setSalario(datos.getSalario());
            c.setFechaIngreso(datos.getFechaIngreso());
            if (datos.getEmpleado() != null && datos.getEmpleado().getId() != null) {
                c.setEmpleado(empleadoRepo.findById(datos.getEmpleado().getId()).orElse(null));
            }
            return ResponseEntity.ok(contratoRepo.save(c));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (!contratoRepo.existsById(id)) return ResponseEntity.notFound().build();
        contratoRepo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
