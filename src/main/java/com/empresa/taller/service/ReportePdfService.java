package com.empresa.taller.service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.empresa.taller.entity.Empleado;
import com.empresa.taller.entity.Proyecto;
import com.empresa.taller.repository.EmpleadoRepository;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

@Service
public class ReportePdfService {

    private final EmpleadoRepository empleadoRepository;

    public ReportePdfService(EmpleadoRepository empleadoRepository) {
        this.empleadoRepository = empleadoRepository;
    }

    public byte[] generarReporteEmpleadosProyectos() {
        List<Empleado> empleados = empleadoRepository.findAllConRelaciones();

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4.rotate(), 32, 32, 36, 36);
        PdfWriter.getInstance(document, out);
        document.open();

        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, new Color(24, 52, 92));
        Font subFont = FontFactory.getFont(FontFactory.HELVETICA, 10, new Color(90, 98, 110));
        Font headFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9.5f, Color.WHITE);
        Font cellFont = FontFactory.getFont(FontFactory.HELVETICA, 9, new Color(33, 37, 41));

        Paragraph titulo = new Paragraph("Reporte de Empleados, Contratos y Proyectos Asignados", titleFont);
        titulo.setSpacingAfter(4);
        document.add(titulo);

        String fechaActual = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        Paragraph subtitulo = new Paragraph(
                "Consulta combinada: Empleado + Departamento + Contrato + Proyecto | Fecha: " + fechaActual, subFont);
        subtitulo.setSpacingAfter(14);
        document.add(subtitulo);

        PdfPTable table = new PdfPTable(6);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{2.2f, 2.3f, 1.8f, 1.9f, 1.2f, 3.0f});

        String[] headers = {"Empleado", "Correo", "Departamento", "Cargo / Contrato", "Salario", "Proyectos Asignados"};
        for (String h : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(h, headFont));
            cell.setBackgroundColor(new Color(24, 52, 92));
            cell.setPadding(7);
            cell.setHorizontalAlignment(h.equals("Salario") ? Element.ALIGN_RIGHT : Element.ALIGN_LEFT);
            table.addCell(cell);
        }

        boolean alternate = false;
        Color zebra = new Color(244, 247, 251);

        for (Empleado e : empleados) {
            Color bg = alternate ? zebra : Color.WHITE;
            alternate = !alternate;

            String depto = e.getDepartamento() != null ? e.getDepartamento().getNombre() : "Sin asignar";
            String cargoContrato = e.getContrato() != null
                    ? e.getContrato().getCargo() + " (" + e.getContrato().getTipoContrato() + ")"
                    : "Sin contrato";
            String salario = e.getContrato() != null ? "$" + e.getContrato().getSalario() : "—";
            String proyectos = e.getProyectos().isEmpty()
                    ? "Ninguno"
                    : e.getProyectos().stream().map(Proyecto::getNombre).collect(Collectors.joining(", "));

            addCell(table, e.getNombreCompleto(), cellFont, bg, Element.ALIGN_LEFT);
            addCell(table, e.getCorreo(), cellFont, bg, Element.ALIGN_LEFT);
            addCell(table, depto, cellFont, bg, Element.ALIGN_LEFT);
            addCell(table, cargoContrato, cellFont, bg, Element.ALIGN_LEFT);
            addCell(table, salario, cellFont, bg, Element.ALIGN_RIGHT);
            addCell(table, proyectos, cellFont, bg, Element.ALIGN_LEFT);
        }

        document.add(table);
        document.add(new Paragraph("\nTotal de empleados registrados: " + empleados.size(), subFont));
        document.close();
        return out.toByteArray();
    }

    private void addCell(PdfPTable table, String text, Font font, Color bg, int align) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBackgroundColor(bg);
        cell.setPadding(6);
        cell.setHorizontalAlignment(align);
        cell.setBorderColor(new Color(220, 224, 230));
        table.addCell(cell);
    }
}
