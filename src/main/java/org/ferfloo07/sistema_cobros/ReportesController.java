package org.ferfloo07.sistema_cobros;

import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Button;

public class ReportesController {
    @FXML
    private CheckBox reporteMensualCobros;
    @FXML
    private CheckBox estudiantesMorosos;
    @FXML
    private CheckBox historialPagos;
    @FXML
    private CheckBox nominaMensual;
    @FXML
    private CheckBox gastosOperativos;
    @FXML
    private CheckBox balanceFinanciero;

    @FXML
    private Button btnGenerarReportes;
    @FXML
    private Button btnExportarPDF;

    @FXML
    public void initialize() {
        // Verificar que los elementos se hayan inyectado correctamente
        if (btnGenerarReportes == null || btnExportarPDF == null) {
            System.err.println("Error: No se han inyectado todos los elementos necesarios");
            return;
        }

        // Configurar eventos para los botones
        btnGenerarReportes.setOnAction(event -> generarReportes());
        btnExportarPDF.setOnAction(event -> exportarAPDF());
    }

    private void generarReportes() {
        System.out.println("Generando reportes seleccionados...");

        if (reporteMensualCobros != null && reporteMensualCobros.isSelected()) {
            System.out.println("- Reporte Mensual de Cobros");
        }
        if (estudiantesMorosos != null && estudiantesMorosos.isSelected()) {
            System.out.println("- Estudiantes Morosos");
        }
        if (historialPagos != null && historialPagos.isSelected()) {
            System.out.println("- Historial de Pagos");
        }
        if (nominaMensual != null && nominaMensual.isSelected()) {
            System.out.println("- Nómina Mensual");
        }
        if (gastosOperativos != null && gastosOperativos.isSelected()) {
            System.out.println("- Gastos Operativos");
        }
        if (balanceFinanciero != null && balanceFinanciero.isSelected()) {
            System.out.println("- Balance Financiero");
        }
    }

    private void exportarAPDF() {
        System.out.println("Exportando a PDF...");
        // Aquí iría la lógica para exportar a PDF
    }
}