package com.empresa.taller.controller.rest;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.empresa.taller.service.ReportePdfService;

@RestController
@RequestMapping("/api/reportes")
public class ReporteRestController {

    private final ReportePdfService reportePdfService;

    public ReporteRestController(ReportePdfService reportePdfService) {
        this.reportePdfService = reportePdfService;
    }

    @GetMapping("/pdf")
    public ResponseEntity<byte[]> descargarPdf() {
        byte[] pdfBytes = reportePdfService.generarReporteEmpleadosProyectos();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=reporte_empleados_proyectos.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }
}
