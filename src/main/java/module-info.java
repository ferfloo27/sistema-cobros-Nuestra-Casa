module org.ferfloo07.sistema_cobros {
    requires javafx.controls;
    requires javafx.fxml;


    opens org.ferfloo07.sistema_cobros to javafx.fxml;
    exports org.ferfloo07.sistema_cobros;
}