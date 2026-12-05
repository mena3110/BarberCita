package com.barbercita.controller;

import com.barbercita.domain.Cita;
import com.barbercita.service.ReporteService;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import com.lowagie.text.Document;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import java.io.ByteArrayOutputStream;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

@Controller
@RequestMapping("/reportes")
@RequiredArgsConstructor
public class ReporteController {

    private final ReporteService reporteService;

 
 // Muestra la pantalla principal de reportes. * Si el usuario proporciona un rango de fechas, se utiliza dicho
 //* período para generar las estadísticas; de lo contrario, se cargan * los datos correspondientes desde el primer día del mes actual
 //* hasta la fecha actual.

    
    @GetMapping("/listado")
    public String listado(
            @RequestParam(required = false) String fechaInicio,
            @RequestParam(required = false) String fechaFin,
            Model model) {

        LocalDate inicio;
        LocalDate fin;

        if (fechaInicio != null && !fechaInicio.isBlank()
                && fechaFin != null && !fechaFin.isBlank()) {

            inicio = LocalDate.parse(fechaInicio);
            fin = LocalDate.parse(fechaFin);

        } else {

            inicio = LocalDate.now().withDayOfMonth(1);
            fin = LocalDate.now();
        }

        cargarReporte(model, inicio, fin);

        return "admin/reportes/listado";
    }

// Genera y descarga un archivo CSV con las citas registradas dentro del rango de fechas seleccionado por el administrador. 
    
    @GetMapping("/excel")
    public ResponseEntity<byte[]> exportarExcel(
            @RequestParam String fechaInicio,
            @RequestParam String fechaFin) {

        LocalDate inicio
                = LocalDate.parse(fechaInicio);

        LocalDate fin
                = LocalDate.parse(fechaFin);

        List<Cita> citas
                = reporteService.obtenerCitasPorPeriodo(
                        inicio,
                        fin);

        String contenido
                = "Fecha,Hora,Cliente,Servicio,Barbero,Estado\n";

        for (Cita cita : citas) {

            contenido += cita.getFecha() + ","
                    + cita.getHora() + ","
                    + cita.getCliente().getNombre() + ","
                    + cita.getServicio().getNombre() + ","
                    + cita.getBarbero().getUsuario().getNombre() + ","
                    + cita.getEstado() + "\n";
        }

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=reporte_citas.csv")
                .contentType(MediaType.TEXT_PLAIN)
                .body(contenido.getBytes());
    }

// Genera y descarga un reporte en formato PDF con el detalle de las citas filtradas según el período indicado.
    @GetMapping("/pdf")
    public ResponseEntity<byte[]> exportarPDF(
            @RequestParam String fechaInicio,
            @RequestParam String fechaFin) throws Exception {

        LocalDate inicio = LocalDate.parse(fechaInicio);
        LocalDate fin = LocalDate.parse(fechaFin);

        List<Cita> citas
                = reporteService.obtenerCitasPorPeriodo(
                        inicio,
                        fin);

        ByteArrayOutputStream baos
                = new ByteArrayOutputStream();

        Document document = new Document();

        PdfWriter.getInstance(document, baos);

        document.open();

        document.add(
                new Paragraph("REPORTE DE CITAS"));

        document.add(
                new Paragraph("Período: "
                        + fechaInicio
                        + " - "
                        + fechaFin));

        document.add(new Paragraph(" "));

        PdfPTable tabla = new PdfPTable(6);

        tabla.addCell("Fecha");
        tabla.addCell("Hora");
        tabla.addCell("Cliente");
        tabla.addCell("Servicio");
        tabla.addCell("Barbero");
        tabla.addCell("Estado");

        for (Cita cita : citas) {

            tabla.addCell(cita.getFecha().toString());
            tabla.addCell(cita.getHora().toString());
            tabla.addCell(cita.getCliente().getNombre());
            tabla.addCell(cita.getServicio().getNombre());
            tabla.addCell(
                    cita.getBarbero()
                            .getUsuario()
                            .getNombre());
            tabla.addCell(cita.getEstado());
        }

        document.add(tabla);

        document.close();

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=reporte_citas.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(baos.toByteArray());
    }

    // Carga en el modelo todas las métricas y estadísticas necesarias para generar el reporte del período seleccionado.
    private void cargarReporte(
            Model model,
            LocalDate inicio,
            LocalDate fin) {

        long totalCitas
                = reporteService.totalCitas(
                        inicio,
                        fin);

        long atendidas
                = reporteService.atendidas(
                        inicio,
                        fin);

        long canceladas
                = reporteService.canceladas(
                        inicio,
                        fin);

        long pendientes
                = reporteService.pendientes(
                        inicio,
                        fin);

        List<Object[]> serviciosMasSolicitados
                = reporteService.obtenerServiciosMasSolicitados(
                        inicio,
                        fin);
        List<Object[]> rendimientoBarberos
                = reporteService.obtenerRendimientoBarberos(
                        inicio,
                        fin);

        long totalAtenciones = rendimientoBarberos.stream()
                .mapToLong(b -> ((Number) b[1]).longValue())
                .sum();

        long totalServicios = serviciosMasSolicitados.stream()
                .mapToLong(s -> ((Number) s[1]).longValue())
                .sum();

        List<Map<String, Object>> serviciosReporte
                = new ArrayList<>();

        for (Object[] servicio : serviciosMasSolicitados) {

            String nombre = (String) servicio[0];

            long cantidad
                    = ((Number) servicio[1]).longValue();

            int porcentaje
                    = totalServicios > 0
                            ? (int) Math.round(
                                    (cantidad * 100.0) / totalServicios)
                            : 0;

            Map<String, Object> dato
                    = new HashMap<>();

            dato.put("nombre", nombre);
            dato.put("cantidad", cantidad);
            dato.put("porcentaje", porcentaje);

            serviciosReporte.add(dato);
        }

        List<Map<String, Object>> rendimientoReporte
                = new ArrayList<>();

        for (Object[] barbero : rendimientoBarberos) {

            String nombre = (String) barbero[0];

            long cantidad
                    = ((Number) barbero[1]).longValue();

            int porcentaje
                    = totalAtenciones > 0
                            ? (int) Math.round(
                                    (cantidad * 100.0) / totalAtenciones)
                            : 0;

            Map<String, Object> dato
                    = new HashMap<>();

            dato.put("nombre", nombre);
            dato.put("cantidad", cantidad);
            dato.put("porcentaje", porcentaje);

            rendimientoReporte.add(dato);
        }

        String servicioTop
                = serviciosReporte.isEmpty()
                ? "Sin datos"
                : serviciosReporte.get(0)
                        .get("nombre")
                        .toString();

        String barberoTop
                = rendimientoReporte.isEmpty()
                ? "Sin datos"
                : rendimientoReporte.get(0)
                        .get("nombre")
                        .toString();

        int porcentajeAtencion
                = totalCitas > 0
                        ? (int) Math.round(
                                (atendidas * 100.0) / totalCitas)
                        : 0;

        int porcentajeCancelacion
                = totalCitas > 0
                        ? (int) Math.round(
                                (canceladas * 100.0) / totalCitas)
                        : 0;

        model.addAttribute(
                "totalCitas",
                totalCitas);

        model.addAttribute(
                "atendidas",
                atendidas);

        model.addAttribute(
                "canceladas",
                canceladas);

        model.addAttribute(
                "pendientes",
                pendientes);

        model.addAttribute(
                "serviciosReporte",
                serviciosReporte);

        model.addAttribute(
                "fechaInicio",
                inicio);

        model.addAttribute(
                "fechaFin",
                fin);

        model.addAttribute(
                "rendimientoReporte",
                rendimientoReporte);

        model.addAttribute(
                "servicioTop",
                servicioTop);

        model.addAttribute(
                "barberoTop",
                barberoTop);

        model.addAttribute(
                "porcentajeAtencion",
                porcentajeAtencion);

        model.addAttribute(
                "porcentajeCancelacion",
                porcentajeCancelacion);
        model.addAttribute(
                "servicioTop",
                servicioTop);

        model.addAttribute(
                "barberoTop",
                barberoTop);

        model.addAttribute(
                "porcentajeAtencion",
                porcentajeAtencion);

        model.addAttribute(
                "porcentajeCancelacion",
                porcentajeCancelacion);

    }
}
