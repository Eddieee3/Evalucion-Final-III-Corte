package com.serviciotecnico.reports;

import com.serviciotecnico.dao.ConexionBD;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JRParameter;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Compila (una sola vez) los JRXML, los llena con datos de PostgreSQL y
 * exporta el resultado a PDF.
 */
public class ReporteService {

    public static final String P_ID_CLIENTE = "P_ID_CLIENTE";

    private static final String JRXML_GENERAL = "/reports/reporte_general_ordenes.jrxml";
    private static final String JRXML_POR_CLIENTE = "/reports/reporte_ordenes_cliente.jrxml";
    private static final Locale LOCALE = Locale.forLanguageTag("es-NI");

    private static final Map<String, JasperReport> CACHE = new ConcurrentHashMap<>();

    /** Reporte 1: todas las órdenes, sin parámetros. */
    public Path generarReporteGeneral() throws JRException, SQLException, IOException {
        return generar(JRXML_GENERAL, new HashMap<>(), "reporte_general_ordenes");
    }

    /** Reporte 2: órdenes de un cliente, filtradas por el parámetro P_ID_CLIENTE. */
    public Path generarReportePorCliente(int idCliente) throws JRException, SQLException, IOException {
        Map<String, Object> parametros = new HashMap<>();
        parametros.put(P_ID_CLIENTE, Integer.valueOf(idCliente));
        return generar(JRXML_POR_CLIENTE, parametros, "reporte_ordenes_cliente_" + idCliente);
    }

    private Path generar(String recursoJrxml, Map<String, Object> parametros, String nombreBase)
            throws JRException, SQLException, IOException {
        JasperReport reporte = compilar(recursoJrxml);
        parametros.put(JRParameter.REPORT_LOCALE, LOCALE);

        JasperPrint print;
        // La conexión se cierra al terminar el llenado del reporte
        try (Connection cn = ConexionBD.obtenerConexion()) {
            print = JasperFillManager.fillReport(reporte, parametros, cn);
        }

        Path carpeta = Path.of(System.getProperty("java.io.tmpdir"), "reportes-servicio-tecnico");
        Files.createDirectories(carpeta);
        String sello = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        Path pdf = carpeta.resolve(nombreBase + "_" + sello + ".pdf");
        JasperExportManager.exportReportToPdfFile(print, pdf.toString());
        return pdf;
    }

    private JasperReport compilar(String recursoJrxml) throws JRException, IOException {
        JasperReport cacheado = CACHE.get(recursoJrxml);
        if (cacheado != null) {
            return cacheado;
        }
        try (InputStream in = ReporteService.class.getResourceAsStream(recursoJrxml)) {
            if (in == null) {
                throw new IOException("No se encontró el archivo " + recursoJrxml);
            }
            JasperReport compilado = JasperCompileManager.compileReport(in);
            CACHE.put(recursoJrxml, compilado);
            return compilado;
        }
    }
}
