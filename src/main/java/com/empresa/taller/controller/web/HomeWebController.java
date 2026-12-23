package com.empresa.taller.controller.web;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.empresa.taller.repository.ContratoRepository;
import com.empresa.taller.repository.DepartamentoRepository;
import com.empresa.taller.repository.EmpleadoRepository;
import com.empresa.taller.repository.ProyectoRepository;
import com.empresa.taller.service.ReportePdfService;

@Controller
public class HomeWebController {

    private final DepartamentoRepository departamentoRepo;
    private final EmpleadoRepository empleadoRepo;
    private final ContratoRepository contratoRepo;
    private final ProyectoRepository proyectoRepo;
    private final ReportePdfService reportePdfService;

    public HomeWebController(DepartamentoRepository departamentoRepo,
                             EmpleadoRepository empleadoRepo,
                             ContratoRepository contratoRepo,
                             ProyectoRepository proyectoRepo,
                             ReportePdfService reportePdfService) {
        this.departamentoRepo = departamentoRepo;
        this.empleadoRepo = empleadoRepo;
        this.contratoRepo = contratoRepo;
        this.proyectoRepo = proyectoRepo;
        this.reportePdfService = reportePdfService;
    }

    @GetMapping("/")
    public String inicio(Model model) {
        model.addAttribute("totalDepartamentos", departamentoRepo.count());
        model.addAttribute("totalEmpleados", empleadoRepo.count());
        model.addAttribute("totalContratos", contratoRepo.count());
        model.addAttribute("totalProyectos", proyectoRepo.count());
        model.addAttribute("empleados", empleadoRepo.findAllConRelaciones());
        return "index";
    }

    @GetMapping("/reportes/pdf")
    public ResponseEntity<byte[]> descargarReportePdf() {
        byte[] pdf = reportePdfService.generarReporteEmpleadosProyectos();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=reporte_empleados_proyectos.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
}
