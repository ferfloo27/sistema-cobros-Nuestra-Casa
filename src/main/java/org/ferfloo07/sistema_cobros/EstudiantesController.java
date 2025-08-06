package org.ferfloo07.sistema_cobros;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.geometry.Pos;
import java.io.IOException;
import java.sql.*;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;

public class EstudiantesController {
    @FXML
    private TableView<Estudiante> tablaEstudiantes;
    @FXML private TableColumn<Estudiante, String> colNombre;
    @FXML private TableColumn<Estudiante, String> colApellido;
    @FXML private TableColumn<Estudiante, String> colTutor;
    @FXML
    private TableColumn<Estudiante, String> colEstado;
    @FXML
    private TableColumn<Estudiante, Void> colAcciones;
    @FXML private Button btnNuevoEst;

    @FXML
    public void initialize() {
        configurarColumnas();
        cargarDatosDesdeBD();
    }

    private void configurarColumnas() {
        // Configurar columnas de datos
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colApellido.setCellValueFactory(new PropertyValueFactory<>("apellido"));
        colTutor.setCellValueFactory(new PropertyValueFactory<>("nombreTutor"));

        // Columna de estado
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
                    circle.setFill("Activo".equals(estado) ? Color.GREEN : Color.RED);
                    setGraphic(container);
                    setText(estado);
                }
            }
        });

        // Columna de acciones
        colAcciones.setCellFactory(param -> new TableCell<>() {
            private final HBox contenedorBotones = new HBox(5);
            private final Button btnVer = new Button("👁️ Ver");
            private final Button btnEditar = new Button("✏️ Editar");
            private final Button btnPagar = new Button("💰 Pagar");

            {
                // Estilo básico para los botones
                String estiloBoton = "-fx-padding: 3 6; -fx-font-size: 12px; -fx-cursor: hand;";

                btnVer.setStyle(estiloBoton + "-fx-background-color: #3498db; -fx-text-fill: white;");
                btnEditar.setStyle(estiloBoton + "-fx-background-color: #f39c12; -fx-text-fill: white;");
                btnPagar.setStyle(estiloBoton + "-fx-background-color: #2ecc71; -fx-text-fill: white;");

                // Configurar acciones
                btnVer.setOnAction(event -> abrirVentanaVer(getCurrentEstudiante()));
                btnEditar.setOnAction(event -> abrirVentanaEditar(getCurrentEstudiante()));
                btnPagar.setOnAction(event -> abrirVentanaPago(getCurrentEstudiante()));

                contenedorBotones.getChildren().addAll(btnVer, btnEditar, btnPagar);
                contenedorBotones.setAlignment(Pos.CENTER);
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : contenedorBotones);
            }

            private Estudiante getCurrentEstudiante() {
                return getTableView().getItems().get(getIndex());
            }
        });
    }

    private void cargarDatosDesdeBD() {
        try {
            Connection conn = DatabaseConnection.getConnection();
            String sql = "SELECT id_estudiante, nombre_estudiante, apellido, nombre_tutor,telefono_tutor, fecha_registro, activo FROM estudiantes";

            // Usa try-with-resources solo para Statement y ResultSet
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {

                ObservableList<Estudiante> estudiantes = FXCollections.observableArrayList();

                while (rs.next()) {

                    LocalDate fechaRegistro = null;
                    Object fechaObj = rs.getObject("fecha_registro");

                    if (fechaObj != null) {
                        if (fechaObj instanceof Date) {
                            fechaRegistro = ((Date)fechaObj).toLocalDate();
                        } else if (fechaObj instanceof Long) {
                            // Manejar timestamp (milisegundos desde epoch)
                            long timestamp = (Long)fechaObj;
                            fechaRegistro = Instant.ofEpochMilli(timestamp).atZone(ZoneId.systemDefault()).toLocalDate();
                        } else if (fechaObj instanceof String) {
                            try {
                                fechaRegistro = LocalDate.parse((String)fechaObj);
                            } catch (DateTimeParseException e) {
                                System.err.println("Formato de fecha no reconocido: " + fechaObj);
                            }
                        }
                    }

                    estudiantes.add(new Estudiante(
                            rs.getInt("id_estudiante"),
                            rs.getString("nombre_estudiante"),
                            rs.getString("apellido"),
                            rs.getString("nombre_tutor"),
                            rs.getString("telefono_tutor"),
                            fechaRegistro,
                            rs.getBoolean("activo")
                    ));
                }

                Platform.runLater(() -> tablaEstudiantes.setItems(estudiantes));
            }
        } catch (SQLException e) {
            Platform.runLater(() -> {
                mostrarAlerta("Error", "No se pudieron cargar los estudiantes: " + e.getMessage());
            });
            e.printStackTrace();
        }
    }

    private void configurarColumnaEstado() {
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
    }

    private void configurarColumnaAcciones() {
        colAcciones.setCellFactory(param -> new TableCell<>() {
            private final HBox contenedorBotones = new HBox(5);
            private final Button btnVer = new Button("👁️ Ver");
            private final Button btnEditar = new Button("✏️ Editar");
            private final Button btnPagar = new Button("💰 Pagar");

            {
                // Estilo básico para los botones
                String estiloBoton = "-fx-padding: 3 6; -fx-font-size: 12px; -fx-cursor: hand;";

                btnVer.setStyle(estiloBoton + "-fx-background-color: #3498db; -fx-text-fill: white;");
                btnEditar.setStyle(estiloBoton + "-fx-background-color: #f39c12; -fx-text-fill: white;");
                btnPagar.setStyle(estiloBoton + "-fx-background-color: #2ecc71; -fx-text-fill: white;");

                // Configurar acciones
                btnVer.setOnAction(event -> abrirVentanaVer(getCurrentEstudiante()));
                btnEditar.setOnAction(event -> abrirVentanaEditar(getCurrentEstudiante()));
                btnPagar.setOnAction(event -> abrirVentanaPago(getCurrentEstudiante()));

                contenedorBotones.getChildren().addAll(btnVer, btnEditar, btnPagar);
                contenedorBotones.setAlignment(Pos.CENTER);
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : contenedorBotones);
            }

            private Estudiante getCurrentEstudiante() {
                return getTableView().getItems().get(getIndex());
            }
        });
    }

    private void abrirVentanaVer(Estudiante estudiante) {
        try {
            FXMLLoader loader = new FXMLLoader(VerEstudianteController.class.getResource("verEstudiante.fxml"));
            Scene scene = new Scene(loader.load(), 400, 300);

            VerEstudianteController controller = loader.getController();
            controller.mostrarDatos(estudiante);

            Stage stage = new Stage();
            stage.setTitle("Detalles del Estudiante");
            stage.setScene(scene);
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
            mostrarAlerta("Error", "No se pudo cargar la ventana de detalles");
        }
    }

    private void abrirVentanaEditar(Estudiante estudiante) {
        try {
            FXMLLoader loader = new FXMLLoader(EditarEstudianteController.class.getResource("editarEstudiante.fxml"));
            Scene scene = new Scene(loader.load(), 400, 300);

            EditarEstudianteController controller = loader.getController();
            controller.setEstudiante(estudiante);
            controller.setCallbackActualizacion(this::actualizarTabla);

            Stage stage = new Stage();
            stage.setScene(scene);
            stage.setTitle("Editar Estudiante");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.show();

        } catch (IOException e) {
            mostrarAlerta("Error", "No se pudo cargar la ventana de edición");
        }
    }

    private void abrirVentanaPago(Estudiante estudiante) {
        try {
            FXMLLoader loader = new FXMLLoader(RegistrarPagoController.class.getResource("registrarPago.fxml"));
            Scene scene = new Scene(loader.load(), 700, 500);

            RegistrarPagoController controller = loader.getController();
            controller.setEstudiante(estudiante);
            controller.setCallbackActualizacion(this::actualizarTabla);

            Stage stage = new Stage();
            stage.setScene(scene);
            stage.setTitle("Registrar Pago");
            stage.show();

        } catch (IOException e) {
            mostrarAlerta("Error", "No se pudo cargar la ventana de pagos");
            e.printStackTrace();
        }
    }

    @FXML
    private void agregarNuevoEstudiante(){
        try {
            FXMLLoader loader = new FXMLLoader(AgregarEstudianteController.class.getResource("agregarEstudiante.fxml"));
            Scene scene = new Scene(loader.load(), 700, 500);

            AgregarEstudianteController controller = loader.getController();
            //controller.setCallbackActualizacion(this::actualizarTabla);

            Stage stage = new Stage();
            stage.setTitle("Nuevo Estudiante");
            stage.setScene(scene);
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.show();

        } catch (IOException e) {
            mostrarAlerta("Error", "No se pudo cargar la ventana de nuevo estudiante");
            e.printStackTrace();
        }
    }

    private void actualizarTabla() {
        // Lógica para refrescar la tabla si es necesario
        System.out.println("Actualizando tabla de estudiantes...");
    }



    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}