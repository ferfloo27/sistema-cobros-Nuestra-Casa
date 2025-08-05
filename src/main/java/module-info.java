module org.ferfloo07.sistema_cobros {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;


    opens org.ferfloo07.sistema_cobros to javafx.fxml;
    exports org.ferfloo07.sistema_cobros;
}