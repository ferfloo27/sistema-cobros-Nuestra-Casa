package org.ferfloo07.sistema_cobros;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class VerEstudianteController {
    @FXML private Label lblNombre;
    @FXML private Label lblGrado;
    @FXML private Label lblMensualidad;
    @FXML private Label lblEstado;
    @FXML private Label lblUltimoPago;

    public void mostrarDatos(Estudiante estudiante) {
        lblNombre.setText(estudiante.getNombre());

        lblEstado.setText(estudiante.getEstado());

    }
}