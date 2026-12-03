package com.serviciotecnico.controllers;

import com.serviciotecnico.App;
import com.serviciotecnico.dao.ClienteDAO;
import com.serviciotecnico.dao.OrdenServicioDAO;
import com.serviciotecnico.models.Cliente;
import com.serviciotecnico.models.OrdenServicio;
import com.serviciotecnico.reports.ReporteService;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TextField;
import net.sf.jasperreports.engine.JRException;

import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;
import java.util.concurrent.Callable;

public class ReportesServicioController {

    @FXML private TextField txtIdCliente;
    @FXML private Button btnReporteGeneral;
    @FXML private Button btnReporteCliente;
    @FXML private ProgressIndicator indicador;
    @FXML private Label lblEstado;

    private final ClienteDAO clienteDAO = new ClienteDAO();
    private final OrdenServicioDAO ordenDAO = new OrdenServicioDAO();
    private final ReporteService reporteService = new ReporteService();

    /** Reporte 1: no depende del contenido del TextField. */
    @FXML
    private void onGenerarReporteGeneral() {
        ejecutar("Generando reporte general...", reporteService::generarReporteGeneral);
    }

    /** Reporte 2: valida el ID, verifica el cliente y sus órdenes, y envía P_ID_CLIENTE. */
    @FXML
    private void onGenerarReportePorCliente() {
        Integer idCliente = validarIdCliente(txtIdCliente.getText());
        if (idCliente == null) {
            txtIdCliente.requestFocus();
            txtIdCliente.selectAll();
            return;
        }

        ejecutar("Generando reporte del cliente " + idCliente + "...", () -> {
            Cliente cliente = clienteDAO.buscarPorId(idCliente)
                    .orElseThrow(() -> new AvisoException(Alert.AlertType.WARNING,
                            "Cliente no encontrado",
                            "No existe un cliente con el ID " + idCliente + "."));

            List<OrdenServicio> ordenes = ordenDAO.listarPorCliente(idCliente);
            if (ordenes.isEmpty()) {
                throw new AvisoException(Alert.AlertType.INFORMATION,
                        "Cliente sin órdenes",
                        "El cliente " + cliente.getNombre() + " (ID " + idCliente
                                + ") no tiene órdenes de servicio registradas.");
            }
            return reporteService.generarReportePorCliente(idCliente);
        });
    }

    /**
     * Valida que el texto sea un entero positivo.
     * @return el ID, o null si es inválido (ya se mostró el Alert)
     */
    private Integer validarIdCliente(String texto) {
        String valor = texto == null ? "" : texto.trim();
        if (valor.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Dato requerido",
                    "Ingrese el ID del cliente para generar el reporte.");
            return null;
        }
        if (!valor.matches("[+-]?\\d+")) {
            mostrarAlerta(Alert.AlertType.WARNING, "ID inválido",
                    "El ID del cliente debe ser un número entero. Valor ingresado: \"" + valor + "\".");
            return null;
        }
        int id;
        try {
            id = Integer.parseInt(valor);
        } catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "ID inválido",
                    "El ID del cliente está fuera del rango permitido.");
            return null;
        }
        if (id <= 0) {
            mostrarAlerta(Alert.AlertType.WARNING, "ID inválido",
                    "El ID del cliente debe ser un entero positivo (mayor que cero).");
            return null;
        }
        return id;
    }

    /** Ejecuta la generación en segundo plano para no congelar la interfaz. */
    private void ejecutar(String mensaje, Callable<Path> trabajo) {
        Task<Path> tarea = new Task<>() {
            @Override
            protected Path call() throws Exception {
                return trabajo.call();
            }
        };

        tarea.setOnSucceeded(e -> {
            ocupado(false, "Reporte generado: " + tarea.getValue().getFileName());
            abrirPdf(tarea.getValue());
        });
        tarea.setOnFailed(e -> {
            ocupado(false, "Listo.");
            manejarError(tarea.getException());
        });

        ocupado(true, mensaje);
        Thread hilo = new Thread(tarea, "generador-reportes");
        hilo.setDaemon(true);
        hilo.start();
    }

    private void manejarError(Throwable error) {
        if (error instanceof AvisoException aviso) {
            mostrarAlerta(aviso.tipo, aviso.titulo, aviso.getMessage());
            return;
        }
        Throwable causa = error;
        while (causa != null) {
            if (causa instanceof SQLException sql) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error de conexión",
                        "No fue posible consultar la base de datos.\n\n" + sql.getMessage());
                return;
            }
            causa = causa.getCause();
        }
        String titulo = (error instanceof JRException) ? "Error al generar el reporte" : "Error inesperado";
        mostrarAlerta(Alert.AlertType.ERROR, titulo, String.valueOf(error.getMessage()));
        error.printStackTrace();
    }

    private void abrirPdf(Path pdf) {
        try {
            App.hostServices().showDocument(pdf.toUri().toString());
        } catch (Exception ex) {
            mostrarAlerta(Alert.AlertType.ERROR, "No se pudo abrir el PDF",
                    "El reporte se generó en:\n" + pdf + "\n\n" + ex.getMessage());
        }
    }

    private void ocupado(boolean enProceso, String estado) {
        btnReporteGeneral.setDisable(enProceso);
        btnReporteCliente.setDisable(enProceso);
        indicador.setVisible(enProceso);
        lblEstado.setText(estado);
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle("Reportes de servicio técnico");
        alerta.setHeaderText(titulo);
        alerta.setContentText(mensaje);
        // Mismo tema oscuro que la ventana principal
        alerta.getDialogPane().getStylesheets().add(
                getClass().getResource("/com/serviciotecnico/views/estilos.css").toExternalForm());
        alerta.showAndWait();
    }

    /** Situación esperada (cliente inexistente o sin órdenes) que se informa con un Alert. */
    private static class AvisoException extends Exception {
        final Alert.AlertType tipo;
        final String titulo;

        AvisoException(Alert.AlertType tipo, String titulo, String mensaje) {
            super(mensaje);
            this.tipo = tipo;
            this.titulo = titulo;
        }
    }
}
