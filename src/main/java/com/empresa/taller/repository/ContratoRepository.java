package com.empresa.taller.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.empresa.taller.entity.Contrato;

public interface ContratoRepository extends JpaRepository<Contrato, Long> {}
