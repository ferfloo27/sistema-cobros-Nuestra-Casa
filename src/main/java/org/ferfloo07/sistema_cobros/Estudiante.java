package org.ferfloo07.sistema_cobros;

import javafx.beans.property.*;
import java.sql.Date;
import java.time.LocalDate;

public class Estudiante {
    private final IntegerProperty id;
    private final StringProperty nombre;
    private final StringProperty apellido;
    private final StringProperty nombreTutor;
    private final StringProperty telefonoTutor;
    private final ObjectProperty<LocalDate> fechaRegistro;
    private final BooleanProperty activo;

    public Estudiante(int id, String nombre, String apellido, String nombreTutor,
                      String telefonoTutor, LocalDate fechaRegistro, boolean activo) {
        this.id = new SimpleIntegerProperty(id);
        this.nombre = new SimpleStringProperty(nombre);
        this.apellido = new SimpleStringProperty(apellido);
        this.nombreTutor = new SimpleStringProperty(nombreTutor);
        this.telefonoTutor = new SimpleStringProperty(telefonoTutor);
        this.fechaRegistro = new SimpleObjectProperty<>(fechaRegistro);
        this.activo = new SimpleBooleanProperty(activo);
    }

    // Getters
    public int getId() { return id.get(); }
    public String getNombre() { return nombre.get(); }
    public String getApellido() { return apellido.get(); }
    public String getNombreTutor() { return nombreTutor.get(); }
    public String getTelefonoTutor() { return telefonoTutor.get(); }
    public LocalDate getFechaRegistro() { return fechaRegistro.get(); }
    public boolean isActivo() { return activo.get(); }

    // Property getters (para JavaFX)
    public IntegerProperty idProperty() { return id; }
    public StringProperty nombreProperty() { return nombre; }
    public StringProperty apellidoProperty() { return apellido; }
    public StringProperty nombreTutorProperty() { return nombreTutor; }
    public StringProperty telefonoTutorProperty() { return telefonoTutor; }
    public ObjectProperty<LocalDate> fechaRegistroProperty() { return fechaRegistro; }
    public BooleanProperty activoProperty() { return activo; }

    // Método para obtener el estado como String
    public String getEstado() {
        return isActivo() ? "Activo" : "Inactivo";
    }

    public void setNombre(String nombre) {
        this.nombre.set(nombre);
    }

    public void setApellido(String apellido) {
        this.apellido.set(apellido);
    }

    public void setNombreTutor(String nombreTutor) {
        this.nombreTutor.set(nombreTutor);
    }

    public void setTelefonoTutor(String telefonoTutor) {
        this.telefonoTutor.set(telefonoTutor);
    }
}