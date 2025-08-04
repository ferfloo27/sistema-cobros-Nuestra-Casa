package org.ferfloo07.sistema_cobros;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.util.Callback;
import javafx.geometry.Pos;

public class EstudiantesController {
    @FXML
    private TableView<Estudiante> tablaEstudiantes;

    @FXML
    private TableColumn<Estudiante, String> colEstado;
    @FXML
    private TableColumn<Estudiante, String> colAcciones;

    @FXML
    public void initialize() {
        // Verificar que las columnas se hayan inyectado correctamente
        if (colEstado == null || colAcciones == null) {
            System.err.println("Error: No se han inyectado todas las columnas necesarias");
            return;
        }

        // Configurar la columna de estado
        colEstado.setCellFactory(column -> new TableCell<>() {
            private final Circle circle = new Circle(5);
            private final HBox container = new HBox(5);

            {
                container.setAlignment(Pos.CENTER_LEFT);
                container.getChildren().add(circle);
            }

            @Override
            protected void updateItem(String estado, boolean empty) {
                super.updateItem(estado, empty);

                if (empty || estado == null) {
                    setGraphic(null);
                    setText(null);
                } else {
                    circle.setFill("Pendiente".equals(estado) ? Color.RED : Color.GREEN);
                    setGraphic(container);
                    setText(estado);
                }
            }
        });

        // Configurar la columna de acciones
        colAcciones.setCellFactory(column -> new TableCell<>() {
            private final Button btn = new Button("✅");

            {
                btn.getStyleClass().add("boton-accion-tabla");
                btn.setOnAction(event -> {
                    Estudiante estudiante = getTableView().getItems().get(getIndex());
                    System.out.println("Acción para: " + estudiante.getNombre());
                });
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : btn);
            }
        });

        // Datos de ejemplo
        ObservableList<Estudiante> estudiantes = FXCollections.observableArrayList(
                new Estudiante("Ana García", "1ª Primaria", "$150", "Pagado", "2024-01-05"),
                new Estudiante("Carlos López", "2ª Primaria", "$150", "Pendiente", "N/A"),
                new Estudiante("María Rodríguez", "3ª Primaria", "$150", "Pagado", "N/A"),
                new Estudiante("José Martinez", "1ª Secundaria", "$200", "Pagado", "2024-01-03")
        );

        tablaEstudiantes.setItems(estudiantes);
    }
}