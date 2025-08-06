package org.ferfloo07.sistema_cobros;

import java.sql.*;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DatabaseConnection {
    private static final Logger logger = Logger.getLogger(DatabaseConnection.class.getName());
    private static final String DB_URL = "jdbc:sqlite:data/sistema_cobros.db"; // Mejor en subcarpeta
    private static Connection connection;

    // Constructor privado para Singleton
    private DatabaseConnection() {
        initializeDatabase();
    }

    public static synchronized Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                // Asegurar que el directorio existe
                new java.io.File("data").mkdirs();

                connection = DriverManager.getConnection(DB_URL);
                // Configuración recomendada
                connection.setAutoCommit(true);
                logger.log(Level.INFO, "Conexión a BD establecida");
            } catch (SQLException e) {
                logger.log(Level.SEVERE, "Error al conectar a la BD", e);
                throw e;
            }
        }
        return connection;
    }

    // No cierres la conexión automáticamente
    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                logger.log(Level.INFO, "Conexión a BD cerrada");
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error al cerrar conexión", e);
        }
    }

    private void initializeDatabase() {
        try {
            // Crear carpeta data si no existe
            new java.io.File("data").mkdirs();

            // Establecer conexión
            connection = DriverManager.getConnection(DB_URL);
            logger.log(Level.INFO, "Conexión a SQLite establecida correctamente");

            // Verificar tablas
            verifyTables();

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error al conectar a la base de datos", e);
            throw new RuntimeException("No se pudo establecer conexión con la BD", e);
        }
    }

    private void verifyTables() {
        try {
            // Verificar si la tabla estudiantes existe
            boolean tablesExist = connection.getMetaData().getTables(null, null, "estudiantes", null).next();

            if (!tablesExist) {
                createTables();
                logger.log(Level.INFO, "Tablas creadas exitosamente");
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error al verificar tablas", e);
        }
    }

    private void createTables() throws SQLException {
        String createEstudiantes = """
            CREATE TABLE IF NOT EXISTS estudiantes (
                id_estudiante INTEGER PRIMARY KEY AUTOINCREMENT,
                nombre_estudiante TEXT NOT NULL,
                apellido TEXT NOT NULL,
                nombre_tutor TEXT NOT NULL,
                telefono_tutor TEXT,
                fecha_registro DATE DEFAULT CURRENT_DATE,
                activo BOOLEAN DEFAULT 1
            )""";

        String createPagos = """
            CREATE TABLE IF NOT EXISTS pagos (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                             estudiante_id INTEGER NOT NULL,
                             monto DECIMAL(10,2) NOT NULL,
                             mes TEXT NOT NULL CHECK(mes IN ('Enero','Febrero','Marzo','Abril','Mayo','Junio','Julio','Agosto','Septiembre','Octubre','Noviembre','Diciembre')),
                             anio INTEGER NOT NULL,
                             fecha_pago DATE DEFAULT CURRENT_DATE,
                             metodo_pago TEXT NOT NULL CHECK(metodo_pago IN ('Efectivo','Transferencia','Otro')),
                             numero_recibo TEXT UNIQUE,
                             observaciones TEXT,
                             FOREIGN KEY (estudiante_id) REFERENCES estudiantes(id_estudiante),
                             CONSTRAINT pago_unico UNIQUE (estudiante_id, mes, anio)
            )""";

        try (var stmt = connection.createStatement()) {
            stmt.execute(createEstudiantes);
            stmt.execute(createPagos);
        }
    }

    // Método para verificar conexión
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn.isValid(2); // Timeout de 2 segundos
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error al probar conexión", e);
            return false;
        }
    }


}