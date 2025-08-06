package org.ferfloo07.sistema_cobros;

import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.print.*;
import javafx.scene.Node;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;

import java.io.IOException;
import java.sql.*;
import java.sql.Date;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.TextStyle;
import java.util.*;
import java.util.stream.Collectors;

public class RegistrarPagoController {
    // Información del estudiante
    @FXML private Label lblIdEstudiante;
    @FXML private Label lblNombreEstudiante;
    @FXML private Label lblTutor;
    @FXML private Label lblTelefono;
    @FXML private Label lblFechaRegistro;
    @FXML private Label lblEstado;
    @FXML private Label lblTituloNombre;

    // Estados y montos por mes
    @FXML private Label lblEstadoEnero, lblEstadoFebrero, lblEstadoMarzo, lblEstadoAbril,
            lblEstadoMayo, lblEstadoJunio, lblEstadoJulio, lblEstadoAgosto,
            lblEstadoSeptiembre, lblEstadoOctubre, lblEstadoNoviembre, lblEstadoDiciembre;
    @FXML private Label lblMontoEnero, lblMontoFebrero, lblMontoMarzo, lblMontoAbril,
            lblMontoMayo, lblMontoJunio, lblMontoJulio, lblMontoAgosto,
            lblMontoSeptiembre, lblMontoOctubre, lblMontoNoviembre, lblMontoDiciembre;

    // Historial de pagos
    @FXML private TableView<Pago> tblHistorialPagos;
    @FXML private TableColumn<Pago, String> colMesAnio;
    @FXML private TableColumn<Pago, String> colMonto;
    @FXML private TableColumn<Pago, String> colFechaPago;
    @FXML private TableColumn<Pago, String> colMetodo;
    @FXML private TableColumn<Pago, String> colEstado;
    @FXML private TableColumn<Pago, String> colRecibo;

    // Nuevo pago
    @FXML private CheckBox chkEnero;
    @FXML private CheckBox chkFebrero;
    @FXML private CheckBox chkMarzo;
    @FXML private CheckBox chkAbril;
    @FXML private CheckBox chkMayo;
    @FXML private CheckBox chkJunio;
    @FXML private CheckBox chkJulio;
    @FXML private CheckBox chkAgosto;
    @FXML private CheckBox chkSeptiembre;
    @FXML private CheckBox chkOctubre;
    @FXML private CheckBox chkNoviembre;
    @FXML private CheckBox chkDiciembre;
    @FXML private ComboBox<String> cbMetodoPago;
    @FXML private Label lblTotalPagar;
    private Map<Integer, MesPago> mesesMap = new HashMap<>();
    private static final Map<Integer, String> MESES_MAP = Map.ofEntries(
            Map.entry(1, "Enero"),
            Map.entry(2, "Febrero"),
            Map.entry(3, "Marzo"),
            Map.entry(4, "Abril"),
            Map.entry(5, "Mayo"),
            Map.entry(6, "Junio"),
            Map.entry(7, "Julio"),
            Map.entry(8, "Agosto"),
            Map.entry(9, "Septiembre"),
            Map.entry(10, "Octubre"),
            Map.entry(11, "Noviembre"),
            Map.entry(12, "Diciembre")
    );

    private Estudiante estudiante;
    private Runnable callbackActualizacion;
    private final double MONTO_MENSUAL = 150.00;

    public void setEstudiante(Estudiante estudiante) {
        this.estudiante = estudiante;
        cargarDatosEstudiante();
        cargarHistorialPagos();
        configurarListenersMeses();
        configurarMesesPendientes();
    }

    public void setCallbackActualizacion(Runnable callback) {
        this.callbackActualizacion = callback;
    }

    @FXML
    public void initialize() {
        inicializarMesesMap();
        // Configurar métodos de pago

        cbMetodoPago.getSelectionModel().selectFirst();

        // Configurar tabla de historial
        configurarColumnasTabla();

    }

    private void inicializarMesesMap() {
        mesesMap.put(1, new MesPago(1, chkEnero, lblEstadoEnero, lblMontoEnero));
        mesesMap.put(2, new MesPago(2, chkFebrero, lblEstadoFebrero, lblMontoFebrero));
        mesesMap.put(3, new MesPago(3, chkMarzo, lblEstadoMarzo, lblMontoMarzo));
        mesesMap.put(4, new MesPago(4, chkAbril, lblEstadoAbril, lblMontoAbril));
        mesesMap.put(5, new MesPago(5, chkMayo, lblEstadoMayo, lblMontoMayo));
        mesesMap.put(6, new MesPago(6, chkJunio, lblEstadoJunio, lblMontoJunio));
        mesesMap.put(7, new MesPago(7, chkJulio, lblEstadoJulio, lblMontoJulio));
        mesesMap.put(8, new MesPago(8, chkAgosto, lblEstadoAgosto, lblMontoAgosto));
        mesesMap.put(9, new MesPago(9, chkSeptiembre, lblEstadoSeptiembre, lblMontoSeptiembre));
        mesesMap.put(10, new MesPago(10, chkOctubre, lblEstadoOctubre, lblMontoOctubre));
        mesesMap.put(11, new MesPago(11, chkNoviembre, lblEstadoNoviembre, lblMontoNoviembre));
        mesesMap.put(12, new MesPago(12, chkDiciembre, lblEstadoDiciembre, lblMontoDiciembre));

    }

    private void cargarDatosEstudiante() {
        lblTituloNombre.setText("Gestión de Pagos " + estudiante.getNombre() + " " + estudiante.getApellido());
        lblNombreEstudiante.setText(estudiante.getNombre() + " " + estudiante.getApellido());
        lblTutor.setText(estudiante.getNombreTutor());
        lblTelefono.setText(estudiante.getTelefonoTutor());

        if (estudiante.getFechaRegistro() != null) {
            lblFechaRegistro.setText(estudiante.getFechaRegistro().format(
                    DateTimeFormatter.ofPattern("dd 'de' MMMM 'de' yyyy", new Locale("es"))));
        }

        String estado = estudiante.isActivo() ? "Activo" : "Inactivo";
        lblEstado.setText(estado);
        lblEstado.setTextFill(estudiante.isActivo() ? Color.GREEN : Color.RED);
    }

    private void configurarColumnasTabla() {
        colMesAnio.setCellValueFactory(cellData -> cellData.getValue().mesAnioProperty());
        colMonto.setCellValueFactory(cellData -> cellData.getValue().montoProperty());
        colFechaPago.setCellValueFactory(cellData -> cellData.getValue().fechaPagoProperty());
        colMetodo.setCellValueFactory(cellData -> cellData.getValue().metodoProperty());
        colEstado.setCellValueFactory(cellData -> cellData.getValue().estadoProperty());
        colRecibo.setCellValueFactory(cellData -> cellData.getValue().reciboProperty());
    }

    private void cargarHistorialPagos() {
        ObservableList<Pago> pagos = FXCollections.observableArrayList();
        String sql = "SELECT id, estudiante_id, monto, mes, anio, fecha_pago, metodo_pago, numero_recibo " +
                "FROM pagos WHERE estudiante_id = ? ORDER BY fecha_pago DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, estudiante.getId());

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    // Manejo robusto de fecha_pago
                    LocalDate fechaPago = null;
                    Object fechaObj = rs.getObject("fecha_pago");

                    if (fechaObj != null) {
                        if (fechaObj instanceof Date) {
                            fechaPago = ((Date) fechaObj).toLocalDate();
                        } else if (fechaObj instanceof Timestamp) {
                            fechaPago = ((Timestamp) fechaObj).toLocalDateTime().toLocalDate();
                        } else if (fechaObj instanceof String) {
                            try {
                                fechaPago = LocalDate.parse((String) fechaObj);
                            } catch (DateTimeParseException e) {
                                System.err.println("Formato de fecha no reconocido: " + fechaObj);
                            }
                        } else if (fechaObj instanceof Long) {
                            fechaPago = Instant.ofEpochMilli((Long) fechaObj)
                                    .atZone(ZoneId.systemDefault())
                                    .toLocalDate();
                        }
                    }

                    // Usar fecha actual si no se pudo parsear
                    if (fechaPago == null) {
                        fechaPago = LocalDate.now();
                        System.err.println("Fecha nula o inválida, usando fecha actual");
                    }

                    // Obtener mes y año de columnas separadas
                    String mes = rs.getString("mes");
                    int anio = rs.getInt("anio");
                    String mesAnio = (mes != null) ? mes + " " + anio : "N/A";

                    // Formatear valores
                    String montoFormateado = String.format("$%.2f", rs.getDouble("monto"));
                    String fechaFormateada = fechaPago.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));

                    // Manejar número de recibo (puede ser null)
                    String numeroRecibo = rs.getString("numero_recibo");
                    String recibo = (numeroRecibo != null && !numeroRecibo.isEmpty()) ?
                            numeroRecibo : "REC-" + rs.getInt("id");

                    pagos.add(new Pago(
                            mesAnio,
                            montoFormateado,
                            fechaFormateada,
                            rs.getString("metodo_pago"),
                            "Pagado",
                            recibo
                    ));
                }
            }
        } catch (SQLException e) {
            Platform.runLater(() -> {
                mostrarAlerta("Error", "No se pudo cargar el historial de pagos: " + e.getMessage());
            });
            e.printStackTrace();
        }

        Platform.runLater(() -> tblHistorialPagos.setItems(pagos));
    }

    private void configurarMesesPendientes() {
        int mesActual = LocalDate.now().getMonthValue();
        int anioActual = LocalDate.now().getYear();

        // Obtener meses pagados desde la BD
        Set<String> mesesPagados = obtenerMesesPagados(estudiante.getId());

        for (Map.Entry<Integer, MesPago> entry : mesesMap.entrySet()) {
            int mes = entry.getKey();
            MesPago mesPago = entry.getValue();
            String mesAnioKey = MESES_MAP.get(mes) + "-" + anioActual;

            if (mesesPagados.contains(mesAnioKey)) {
                // Mes ya pagado
                configurarMesPagado(mesPago);
            } else if (mes < mesActual) {
                // Mes vencido
                configurarMesVencido(mesPago);
            } else if (mes == mesActual) {
                // Mes actual
                configurarMesActual(mesPago);
            } else {
                // Meses futuros
                configurarMesFuturo(mesPago);
            }
        }
    }

    private Set<String> obtenerMesesPagados(int idEstudiante) {
        Set<String> mesesPagados = new HashSet<>();
        String sql = "SELECT mes, anio FROM pagos WHERE estudiante_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, idEstudiante);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                mesesPagados.add(rs.getString("mes") + "-" + rs.getInt("anio"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return mesesPagados;
    }

    private void configurarMesPagado(MesPago mesPago) {
        mesPago.setPagado(true);
        mesPago.getCheckBox().setSelected(false);
        mesPago.getCheckBox().setDisable(true);
        mesPago.getLabelEstado().setText("✓ Pagado");
        mesPago.getLabelEstado().setStyle("-fx-text-fill: green;");
        // Configurar monto
        mesPago.getLabelMonto().setText(String.format("$%.2f", mesPago.getMonto()));
    }

    private void configurarMesVencido(MesPago mesPago) {
        mesPago.setPagado(false);
        mesPago.getCheckBox().setSelected(true);
        mesPago.getCheckBox().setDisable(false);
        mesPago.getLabelEstado().setText("⚠ Retraso");
        mesPago.getLabelEstado().setStyle("-fx-text-fill: red;");
        // Permitir editar monto
        configurarEdicionMonto(mesPago);
    }

    private void configurarMesActual(MesPago mesPago) {
        mesPago.setPagado(false);
        mesPago.getCheckBox().setSelected(true);
        mesPago.getCheckBox().setDisable(false);
        mesPago.getLabelEstado().setText("Pendiente");
        mesPago.getLabelEstado().setStyle("-fx-text-fill: orange;");
        // Permitir editar monto
        configurarEdicionMonto(mesPago);
    }

    private void configurarMesFuturo(MesPago mesPago) {
        mesPago.setPagado(false);
        mesPago.getCheckBox().setSelected(false);
        mesPago.getCheckBox().setDisable(false);
        mesPago.getLabelEstado().setText("");
        mesPago.getLabelEstado().setStyle("");
        // Configurar monto
        mesPago.getLabelMonto().setText(String.format("$%.2f", mesPago.getMonto()));
    }

    private void configurarEdicionMonto(MesPago mesPago) {
        mesPago.getLabelMonto().setOnMouseClicked(e -> {
            TextInputDialog dialog = new TextInputDialog(String.valueOf(mesPago.getMonto()));
            dialog.setTitle("Editar Monto");
            dialog.setHeaderText("Ingrese el nuevo monto para " + MESES_MAP.get(mesPago.getNumeroMes()));
            dialog.setContentText("Monto:");

            Optional<String> result = dialog.showAndWait();
            result.ifPresent(montoStr -> {
                try {
                    double nuevoMonto = Double.parseDouble(montoStr);
                    mesPago.setMonto(nuevoMonto);
                    mesPago.getLabelMonto().setText(String.format("$%.2f", nuevoMonto));
                    calcularTotal();
                } catch (NumberFormatException ex) {
                    mostrarAlerta("Error", "Ingrese un valor numérico válido");
                }
            });
        });
    }

    private void configurarListenersMeses() {
        ChangeListener<Boolean> listener = (obs, oldVal, newVal) -> calcularTotal();

        chkEnero.selectedProperty().addListener(listener);
        chkFebrero.selectedProperty().addListener(listener);
        chkMarzo.selectedProperty().addListener(listener);
        chkAbril.selectedProperty().addListener(listener);
        chkMayo.selectedProperty().addListener(listener);
        chkJunio.selectedProperty().addListener(listener);
        chkJulio.selectedProperty().addListener(listener);
        chkAgosto.selectedProperty().addListener(listener);
        chkSeptiembre.selectedProperty().addListener(listener);
        chkOctubre.selectedProperty().addListener(listener);
        chkNoviembre.selectedProperty().addListener(listener);
        chkDiciembre.selectedProperty().addListener(listener);
    }
    private void calcularTotal() {
        double total = obtenerMesesSeleccionados().stream()
                .mapToDouble(MesPago::getMonto)
                .sum();
        lblTotalPagar.setText(String.format("$%.2f", total));
    }

    private ObservableList<CheckBox> obtenerCheckboxesMeses() {
        return FXCollections.observableArrayList(
                chkEnero, chkFebrero, chkMarzo, chkAbril, chkMayo, chkJunio,
                chkJulio, chkAgosto, chkSeptiembre, chkOctubre, chkNoviembre, chkDiciembre
        );
    }

    @FXML
    private void registrarPago() {
        if (!validarPago()) {
            return;
        }

        try {
            // Registrar en base de datos
            registrarPagoEnBD();

            // Generar recibo
            generarReciboVisual();

            // Mostrar confirmación
            mostrarAlerta("Pago Registrado", "El pago se ha registrado correctamente");

            // Actualizar tabla principal si es necesario
            if (callbackActualizacion != null) {
                callbackActualizacion.run();
            }

            // Actualizar historial
            cargarHistorialPagos();

        } catch (SQLException e) {
            mostrarAlerta("Error", "No se pudo registrar el pago: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private boolean validarPago() {
        if (obtenerMesesSeleccionados().isEmpty()) {
            mostrarAlerta("Error", "Seleccione al menos un mes a pagar");
            return false;
        }

        if (cbMetodoPago.getValue() == null || cbMetodoPago.getValue().isEmpty()) {
            mostrarAlerta("Error", "Seleccione un método de pago");
            return false;
        }

        return true;
    }

    private void registrarPagoEnBD() throws SQLException {
        String metodoPago = cbMetodoPago.getValue();
        int anioActual = LocalDate.now().getYear();
        String numeroRecibo = generarNumeroReciboUnico();

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);

            try {
                for (MesPago mesPago : obtenerMesesSeleccionados()) {
                    String nombreMes = MESES_MAP.get(mesPago.getNumeroMes());

                    String sql = "INSERT INTO pagos " +
                            "(estudiante_id, monto, mes, anio, metodo_pago, numero_recibo) " +
                            "VALUES (?, ?, ?, ?, ?, ?)";

                    try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                        pstmt.setInt(1, estudiante.getId());
                        pstmt.setDouble(2, mesPago.getMonto());
                        pstmt.setString(3, nombreMes);
                        pstmt.setInt(4, anioActual);
                        pstmt.setString(5, metodoPago);
                        pstmt.setString(6, numeroRecibo);

                        pstmt.executeUpdate();
                    }
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    private String generarNumeroReciboUnico() {
        return "REC-" + System.currentTimeMillis();
    }



    private ObservableList<MesPago> obtenerMesesSeleccionados() {
        return FXCollections.observableArrayList(mesesMap.values().stream()
                .filter(mesPago -> !mesPago.isPagado() && mesPago.getCheckBox().isSelected())
                .collect(Collectors.toList()));
    }

    private void generarReciboVisual() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("recibo_view.fxml"));
            Scene scene = new Scene(loader.load(), 600, 800);
            ReciboController controller = loader.getController();

            // Preparar detalles del pago
            ObservableList<ReciboController.PagoDetalle> detalles = FXCollections.observableArrayList();
            int anioActual = LocalDate.now().getYear();

            // Usar los meses seleccionados del mapa de MesPago
            for (MesPago mesPago : obtenerMesesSeleccionados()) {
                String nombreMes = MESES_MAP.get(mesPago.getNumeroMes());
                detalles.add(new ReciboController.PagoDetalle(
                        "Mensualidad - " + nombreMes,
                        String.valueOf(anioActual),
                        String.format("$%.2f", mesPago.getMonto()) // Usar el monto específico de cada mes
                ));
            }

            // Calcular total usando los montos reales
            double total = obtenerMesesSeleccionados().stream()
                    .mapToDouble(MesPago::getMonto)
                    .sum();

            // Configurar el controlador del recibo
            controller.setDatosRecibo(
                    estudiante,
                    cbMetodoPago.getValue(),
                    total,
                    detalles
            );

            // Mostrar la ventana
            Stage stage = new Stage();
            stage.setTitle("Recibo de Pago");
            stage.setScene(scene);
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
            mostrarAlerta("Error", "No se pudo generar el recibo: " + e.getMessage());
        }
    }

    @FXML
    private void cancelar() {
        ((Stage) lblNombreEstudiante.getScene().getWindow()).close();
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    // Clase interna para representar los pagos en la tabla
    public static class Pago {
        private final StringProperty mesAnio;
        private final StringProperty monto;
        private final StringProperty fechaPago;
        private final StringProperty metodo;
        private final StringProperty estado;
        private final StringProperty recibo;

        public Pago(String mesAnio, String monto, String fechaPago, String metodo, String estado, String recibo) {
            this.mesAnio = new SimpleStringProperty(mesAnio);
            this.monto = new SimpleStringProperty(monto);
            this.fechaPago = new SimpleStringProperty(fechaPago);
            this.metodo = new SimpleStringProperty(metodo);
            this.estado = new SimpleStringProperty(estado);
            this.recibo = new SimpleStringProperty(recibo);
        }

        // Getters y property methods...
        public StringProperty mesAnioProperty() { return mesAnio; }
        public StringProperty montoProperty() { return monto; }
        public StringProperty fechaPagoProperty() { return fechaPago; }
        public StringProperty metodoProperty() { return metodo; }
        public StringProperty estadoProperty() { return estado; }
        public StringProperty reciboProperty() { return recibo; }
    }
}