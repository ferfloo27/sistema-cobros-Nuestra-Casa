package org.ferfloo07.sistema_cobros;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.StackPane;
import java.io.IOException;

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
}