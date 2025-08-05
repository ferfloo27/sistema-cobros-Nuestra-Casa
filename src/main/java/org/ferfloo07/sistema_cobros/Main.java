package org.ferfloo07.sistema_cobros;

import javafx.application.Platform;

public class Main {
    public static void main(String[] args) {
        if (DatabaseConnection.testConnection()){
            System.out.print("Conexion a Bd funciona ");
            MainApplication.main(args);
        }else {
            System.out.print("Conexion a Bd no funciona ");
            Platform.exit();
        }
    }
}
