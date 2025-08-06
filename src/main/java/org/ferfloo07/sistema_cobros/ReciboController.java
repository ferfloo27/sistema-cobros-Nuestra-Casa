package org.ferfloo07.sistema_cobros;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.print.*;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TableView;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.scene.transform.Scale;
import javafx.stage.Stage;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class ReciboController {
    @FXML private Text txtNumeroRecibo;
    @FXML private Text txtFecha;
    @FXML private Text txtHora;
    @FXML private Text txtEstudiante;
    @FXML private Text txtTutor;
    @FXML private Text txtTelefono;
    @FXML private Text txtMetodoPago;
    @FXML private TableView<PagoDetalle> tblDetallePago;
    @FXML private Text txtTotal;
    @FXML private Text txtInfoAdicional;
    @FXML private Button btnImprimir;
    @FXML private Button btnCerrar;

    public void setDatosRecibo(Estudiante estudiante, String metodoPago, double total, ObservableList<PagoDetalle> detalles) {
        // Generar número de recibo único
        String numeroRecibo = "REC-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MMddHHmmss"));
        txtNumeroRecibo.setText(numeroRecibo);

        // Fecha y hora actual
        LocalDateTime ahora = LocalDateTime.now();
        txtFecha.setText(ahora.format(DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy", new Locale("es"))));
        txtHora.setText(ahora.format(DateTimeFormatter.ofPattern("HH:mm")));

        // Datos del estudiante
        txtEstudiante.setText(estudiante.getNombre() + " " + estudiante.getApellido());
        txtTutor.setText(estudiante.getNombreTutor());
        txtTelefono.setText(estudiante.getTelefonoTutor());
        txtMetodoPago.setText(metodoPago);

        // Detalles del pago
        tblDetallePago.setItems(detalles);
        txtTotal.setText(String.format("$%.2f", total));

        // Información adicional
        txtInfoAdicional.setText(String.format(
                "ID Estudiante: %d | Fecha de registro: %s",
                estudiante.getId(),
                estudiante.getFechaRegistro().format(DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy", new Locale("es")))
        ));
    }

    @FXML
    private void imprimirRecibo() {
        PrinterJob job = PrinterJob.createPrinterJob();
        if (job != null && job.showPrintDialog(btnImprimir.getScene().getWindow())) {
            boolean success = job.printPage(tblDetallePago.getParent());
            if (success) {
                job.endJob();
                mostrarAlerta("Impresión", "Recibo impreso correctamente");
            } else {
                mostrarAlerta("Error", "No se pudo imprimir el recibo");
            }
        }
    }

    @FXML
    private void cerrarVentana() {
        ((Stage) btnCerrar.getScene().getWindow()).close();
    }
    private void mostrarAlerta(String titulo, String mensaje) {

    }


    public static class PagoDetalle {
        private final String concepto;
        private final String anio;
        private final String monto;

        public PagoDetalle(String concepto, String anio, String monto) {
            this.concepto = concepto;
            this.anio = anio;
            this.monto = monto;
        }

        public String getConcepto() { return concepto; }
        public String getAnio() { return anio; }
        public String getMonto() { return monto; }
    }
}