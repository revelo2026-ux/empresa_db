package com.empresa.taller.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.empresa.taller.entity.Departamento;

public interface DepartamentoRepository extends JpaRepository<Departamento, Long> {}
