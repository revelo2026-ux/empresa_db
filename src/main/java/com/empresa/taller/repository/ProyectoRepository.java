package com.empresa.taller.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.empresa.taller.entity.Proyecto;

public interface ProyectoRepository extends JpaRepository<Proyecto, Long> {}
