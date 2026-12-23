package com.empresa.taller.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.empresa.taller.entity.Empleado;

public interface EmpleadoRepository extends JpaRepository<Empleado, Long> {
    @Query("SELECT DISTINCT e FROM Empleado e " +
           "LEFT JOIN FETCH e.departamento " +
           "LEFT JOIN FETCH e.contrato " +
           "LEFT JOIN FETCH e.proyectos " +
           "ORDER BY e.apellido ASC, e.nombre ASC")
    List<Empleado> findAllConRelaciones();

    List<Empleado> findByContratoIsNull();
}
