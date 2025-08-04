package org.ferfloo07.sistema_cobros;

public class Estudiante {
    private String nombre;
    private String grado;
    private String mensualidad;
    private String estado;
    private String fechaPago;
    private String dummy; // Para la columna de acciones

    public Estudiante(String nombre, String grado, String mensualidad, String estado, String fechaPago) {
        this.nombre = nombre;
        this.grado = grado;
        this.mensualidad = mensualidad;
        this.estado = estado;
        this.fechaPago = fechaPago;
        this.dummy = ""; // Valor dummy para la columna de acciones
    }

    // Getters (los setters no son necesarios para este ejemplo)
    public String getNombre() { return nombre; }
    public String getGrado() { return grado; }
    public String getMensualidad() { return mensualidad; }
    public String getEstado() { return estado; }
    public String getFechaPago() { return fechaPago; }
    public String getDummy() { return dummy; }
}