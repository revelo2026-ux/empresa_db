package com.empresa.taller.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Entity
@Table(name = "contratos")
public class Contrato {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El cargo es obligatorio")
    @Column(nullable = false, length = 100)
    private String cargo;

    @NotBlank(message = "El tipo de contrato es obligatorio")
    @Column(nullable = false, length = 60)
    private String tipoContrato;

    @NotNull(message = "El salario es obligatorio")
    @Positive(message = "El salario debe ser mayor a 0")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal salario;

    @NotNull(message = "La fecha de ingreso es obligatoria")
    @Column(nullable = false)
    private LocalDate fechaIngreso;

    @OneToOne
    @JoinColumn(name = "empleado_id", unique = true)
    @JsonIgnoreProperties({"contrato", "departamento", "proyectos"})
    private Empleado empleado;

    public Contrato() {}

    public Contrato(String cargo, String tipoContrato, BigDecimal salario, LocalDate fechaIngreso, Empleado empleado) {
        this.cargo = cargo;
        this.tipoContrato = tipoContrato;
        this.salario = salario;
        this.fechaIngreso = fechaIngreso;
        this.empleado = empleado;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCargo() { return cargo; }
    public void setCargo(String cargo) { this.cargo = cargo; }
    public String getTipoContrato() { return tipoContrato; }
    public void setTipoContrato(String tipoContrato) { this.tipoContrato = tipoContrato; }
    public BigDecimal getSalario() { return salario; }
    public void setSalario(BigDecimal salario) { this.salario = salario; }
    public LocalDate getFechaIngreso() { return fechaIngreso; }
    public void setFechaIngreso(LocalDate fechaIngreso) { this.fechaIngreso = fechaIngreso; }
    public Empleado getEmpleado() { return empleado; }
    public void setEmpleado(Empleado empleado) { this.empleado = empleado; }
}
