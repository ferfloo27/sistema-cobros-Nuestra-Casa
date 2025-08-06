package org.ferfloo07.sistema_cobros;

import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class EditarEstudianteController {
    @FXML private TextField tfNombre;
    @FXML private TextField tfGrado;
    @FXML private TextField tfMensualidad;

    private Estudiante estudiante;
    private Runnable callbackActualizacion;

    public void setEstudiante(Estudiante estudiante) {
        this.estudiante = estudiante;
        // Mostrar los datos actuales en los campos
        tfNombre.setText(estudiante.getNombre());

    }

    public void setCallbackActualizacion(Runnable callback) {
        this.callbackActualizacion = callback;
    }

    @FXML
    private void guardarCambios() {
        // Actualizar el objeto estudiante con los nuevos valores
        estudiante.setNombre(tfNombre.getText());

        // Aquí deberías también actualizar en la base de datos

        // Ejecutar el callback para actualizar la tabla principal
        if (callbackActualizacion != null) {
            callbackActualizacion.run();
        }

        // Cerrar la ventana
        ((Stage) tfNombre.getScene().getWindow()).close();
    }

    @FXML
    private void cancelar() {
        ((Stage) tfNombre.getScene().getWindow()).close();
    }
}