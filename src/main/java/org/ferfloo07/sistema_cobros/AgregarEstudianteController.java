package org.ferfloo07.sistema_cobros;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.sql.*;
import java.time.LocalDate;

public class AgregarEstudianteController {
    @FXML private TextField txtNombre;
    @FXML private TextField txtApellido;
    @FXML private TextField txtTutor;
    @FXML private TextField txtTelefonoTutor;
    @FXML private DatePicker dpFechaRegistro;
    @FXML private CheckBox cbActivo;

    @FXML
    public void initialize() {
        // Configurar fecha actual por defecto
        dpFechaRegistro.setValue(LocalDate.now());
        System.out.print("fecha" + dpFechaRegistro.getValue());
        System.out.print("fecha2" + Date.valueOf(dpFechaRegistro.getValue()));
    }

    @FXML
    private void registrarEstudiante() {
        if (!validarCampos()) {
            return;
        }

        try {
            // Obtener datos del formulario
            String nombre = txtNombre.getText().trim();
            String apellido = txtApellido.getText().trim();
            String tutor = txtTutor.getText().trim();
            String telefono = txtTelefonoTutor.getText().trim();
            LocalDate fechaRegistro = dpFechaRegistro.getValue();
            boolean activo = cbActivo.isSelected();


            // Insertar en la base de datos
            try (Connection conn = DatabaseConnection.getConnection()) {
                String sql = "INSERT INTO estudiantes (nombre_estudiante, apellido, nombre_tutor, telefono_tutor, fecha_registro, activo) " +
                        "VALUES (?, ?, ?, ?, ?, ?)";

                try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    pstmt.setString(1, nombre);
                    pstmt.setString(2, apellido);
                    pstmt.setString(3, tutor);
                    pstmt.setString(4, telefono.isEmpty() ? null : telefono);
                    pstmt.setDate(5, Date.valueOf(dpFechaRegistro.getValue()));
                    pstmt.setBoolean(6, activo);

                    int affectedRows = pstmt.executeUpdate();

                    if (affectedRows > 0) {
                        mostrarAlerta("Éxito", "Estudiante registrado correctamente");
                        cerrarVentana();
                    }
                }
            }
        } catch (SQLException e) {
            mostrarAlerta("Error", "No se pudo registrar el estudiante: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private boolean validarCampos() {
        if (txtNombre.getText().trim().isEmpty()) {
            mostrarAlerta("Error", "El nombre del estudiante es obligatorio");
            return false;
        }

        if (txtApellido.getText().trim().isEmpty()) {
            mostrarAlerta("Error", "El apellido del estudiante es obligatorio");
            return false;
        }

        if (txtTutor.getText().trim().isEmpty()) {
            mostrarAlerta("Error", "El nombre del tutor es obligatorio");
            return false;
        }

        if (dpFechaRegistro.getValue() == null) {
            mostrarAlerta("Error", "La fecha de registro es obligatoria");
            return false;
        }

        return true;
    }

    @FXML
    private void cancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        ((Stage) txtNombre.getScene().getWindow()).close();
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}