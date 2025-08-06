package org.ferfloo07.sistema_cobros;

import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;

public class MesPago {
    private final int numeroMes;
    private final CheckBox checkBox;
    private final Label labelEstado;
    private final Label labelMonto;
    private boolean pagado;
    private double monto;

    public MesPago(int numeroMes, CheckBox checkBox, Label labelEstado, Label labelMonto) {
        this.numeroMes = numeroMes;
        this.checkBox = checkBox;
        this.labelEstado = labelEstado;
        this.labelMonto = labelMonto;
        this.monto = 150.00; // Valor por defecto
    }

    // Getters y setters

    public int getNumeroMes() {
        return numeroMes;
    }

    public CheckBox getCheckBox() {
        return checkBox;
    }

    public Label getLabelEstado() {
        return labelEstado;
    }

    public Label getLabelMonto() {
        return labelMonto;
    }

    public boolean isPagado() {
        return pagado;
    }

    public double getMonto() {
        return monto;
    }

    public void setPagado(boolean pagado) {
        this.pagado = pagado;
    }

    public void setMonto(double monto) {
        this.monto = monto;
    }
}
