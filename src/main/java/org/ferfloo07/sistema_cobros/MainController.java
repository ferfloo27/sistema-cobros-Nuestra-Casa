package org.ferfloo07.sistema_cobros;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.util.Duration;

import java.io.IOException;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class MainController {
    @FXML private StackPane contentPane;
    @FXML private ToggleButton dashboardBtn;
    @FXML private ToggleButton estudiantesBtn;
    @FXML private ToggleButton personalBtn;
    @FXML private ToggleButton reportesBtn;
    @FXML private ToggleButton configuracionBtn;

    private ToggleGroup navToggleGroup;

    @FXML
    public void initialize() {
        try {
            DatabaseConnection.getConnection();
            showTempMessage("✓ Base de datos conectada", Color.GREEN);
            printAllEstudiantes();

        } catch (Exception e) {
            showTempMessage("✗ Error conectando a BD", Color.RED);
        }
        // Crear y configurar el ToggleGroup programáticamente
        navToggleGroup = new ToggleGroup();
        dashboardBtn.setToggleGroup(navToggleGroup);
        estudiantesBtn.setToggleGroup(navToggleGroup);
        personalBtn.setToggleGroup(navToggleGroup);
        reportesBtn.setToggleGroup(navToggleGroup);
        configuracionBtn.setToggleGroup(navToggleGroup);

        // Seleccionar Dashboard por defecto
        dashboardBtn.setSelected(true);
        loadView("dashboard-view.fxml");

        // Configurar listener para cambios
        navToggleGroup.selectedToggleProperty().addListener((obs, oldToggle, newToggle) -> {
            if (newToggle != null) {
                ToggleButton selectedButton = (ToggleButton) newToggle;
                String viewName = selectedButton.getUserData().toString() + "-view.fxml";
                loadView(viewName);
            }
        });

    }

    @FXML
    private void handleNavButtonClick() {
        // El cambio se maneja automáticamente con el ToggleGroup
    }

    private void loadView(String fxmlFile) {
        try {
            contentPane.getChildren().clear();
            contentPane.getChildren().add(FXMLLoader.load(getClass().getResource(fxmlFile)));
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Error al cargar la vista: " + fxmlFile);
        }
    }

    private void showTempMessage(String message, Color color) {
        Label messageLabel = new Label(message);
        messageLabel.setStyle("-fx-text-fill: " + toHex(color) + "; -fx-font-weight: bold;");
        StackPane.setAlignment(messageLabel, Pos.TOP_RIGHT);
        StackPane.setMargin(messageLabel, new Insets(10, 10, 0, 0));

        contentPane.getChildren().add(messageLabel);

        new Timeline(new KeyFrame(
                Duration.seconds(10),
                e -> contentPane.getChildren().remove(messageLabel))
        ).play();
    }

    private String toHex(Color color) {
        return String.format("#%02X%02X%02X",
                (int)(color.getRed() * 255),
                (int)(color.getGreen() * 255),
                (int)(color.getBlue() * 255));
    }

    public static void printAllEstudiantes() {
        String sql = "SELECT * FROM estudiantes ORDER BY id_estudiante";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            System.out.println("\n📋 LISTA DE ESTUDIANTES REGISTRADOS");
            System.out.println("------------------------------------------------------------------");
            System.out.printf("| %-3s | %-20s | %-15s | %-15s | %-12s | %-10s | %-6s |%n",
                    "ID", "Nombre Estudiante", "Apellido", "Tutor", "Teléfono", "Registro", "Activo");
            System.out.println("------------------------------------------------------------------");

            while (rs.next()) {
                System.out.printf("| %-3d | %-20s | %-15s | %-15s | %-12s | %-10s | %-6s |%n",
                        rs.getInt("id_estudiante"),
                        rs.getString("nombre_estudiante"),
                        rs.getString("apellido"),
                        rs.getString("nombre_tutor"),
                        rs.getString("telefono_tutor") != null ? rs.getString("telefono_tutor") : "N/A",
                        rs.getDate("fecha_registro"),
                        rs.getBoolean("activo") ? "Sí" : "No");
            }
            System.out.println("------------------------------------------------------------------");

        } catch (SQLException e) {
            System.err.println("❌ Error al leer estudiantes: " + e.getMessage());
        }
    }

}