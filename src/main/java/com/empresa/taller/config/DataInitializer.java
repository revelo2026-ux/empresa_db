package com.empresa.taller.config;

import com.empresa.taller.entity.*;
import com.empresa.taller.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initDatabase(
            DepartamentoRepository departamentoRepo,
            EmpleadoRepository empleadoRepo,
            ContratoRepository contratoRepo,
            ProyectoRepository proyectoRepo) {
        return args -> {
            if (departamentoRepo.count() > 0) return;

            Departamento depTI = departamentoRepo.save(
                    new Departamento("Tecnología", "Desarrollo de software e infraestructura", "Piso 4"));
            Departamento depRRHH = departamentoRepo.save(
                    new Departamento("Talento Humano", "Gestión de personal y nómina", "Piso 2"));
            Departamento depFin = departamentoRepo.save(
                    new Departamento("Finanzas", "Contabilidad y presupuestos", "Piso 3"));

            Proyecto p1 = proyectoRepo.save(new Proyecto(
                    "Portal Web Corporativo", "Rediseño de intranet",
                    LocalDate.of(2026, 1, 15), "Activo", new BigDecimal("45000.00")));
            Proyecto p2 = proyectoRepo.save(new Proyecto(
                    "Migración a la Nube", "Microservicios y base de datos",
                    LocalDate.of(2026, 3, 1), "Activo", new BigDecimal("68000.00")));
            Proyecto p3 = proyectoRepo.save(new Proyecto(
                    "Auditoría Anual 2026", "Revisión financiera",
                    LocalDate.of(2026, 2, 10), "En Pausa", new BigDecimal("18500.00")));

            Empleado e1 = new Empleado("Carlos", "Mendoza", "carlos.mendoza@empresa.com", depTI);
            e1.setProyectos(Set.of(p1, p2));
            e1 = empleadoRepo.save(e1);

            Empleado e2 = new Empleado("Ana", "Salazar", "ana.salazar@empresa.com", depTI);
            e2.setProyectos(Set.of(p1));
            e2 = empleadoRepo.save(e2);

            Empleado e3 = new Empleado("Luis", "Paredes", "luis.paredes@empresa.com", depFin);
            e3.setProyectos(Set.of(p2, p3));
            e3 = empleadoRepo.save(e3);

            Empleado e4 = new Empleado("María", "Torres", "maria.torres@empresa.com", depRRHH);
            e4.setProyectos(Set.of(p3));
            e4 = empleadoRepo.save(e4);

            contratoRepo.save(new Contrato("Arquitecto Backend", "Indefinido",
                    new BigDecimal("2800.00"), LocalDate.of(2023, 5, 10), e1));
            contratoRepo.save(new Contrato("Desarrolladora Full Stack", "Indefinido",
                    new BigDecimal("2200.00"), LocalDate.of(2024, 2, 1), e2));
            contratoRepo.save(new Contrato("Analista Financiero", "Por Proyecto",
                    new BigDecimal("1950.00"), LocalDate.of(2025, 1, 20), e3));
            contratoRepo.save(new Contrato("Especialista de RR.HH.", "Indefinido",
                    new BigDecimal("1800.00"), LocalDate.of(2024, 8, 12), e4));
        };
    }
}
