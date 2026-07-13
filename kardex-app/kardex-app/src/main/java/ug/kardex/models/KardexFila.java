package ug.kardex.models;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;

public class KardexFila {

    private final SimpleStringProperty fecha = new SimpleStringProperty("");
    private final SimpleStringProperty detalle = new SimpleStringProperty("");

    private final SimpleIntegerProperty entradaCantidad = new SimpleIntegerProperty();
    private final SimpleDoubleProperty entradaCostoUnitario = new SimpleDoubleProperty();
    private final SimpleDoubleProperty entradaCostoTotal = new SimpleDoubleProperty();

    private final SimpleIntegerProperty salidaCantidad = new SimpleIntegerProperty();
    private final SimpleDoubleProperty salidaCostoUnitario = new SimpleDoubleProperty();
    private final SimpleDoubleProperty salidaCostoTotal = new SimpleDoubleProperty();

    private final SimpleIntegerProperty saldoCantidad = new SimpleIntegerProperty();
    private final SimpleDoubleProperty saldoCostoPromedio = new SimpleDoubleProperty();
    private final SimpleDoubleProperty saldoValorTotal = new SimpleDoubleProperty();

    public String getFecha() { return fecha.get(); }
    public String getDetalle() { return detalle.get(); }
    public int getEntradaCantidad() { return entradaCantidad.get(); }
    public double getEntradaCostoUnitario() { return entradaCostoUnitario.get(); }
    public double getEntradaCostoTotal() { return entradaCostoTotal.get(); }
    public int getSalidaCantidad() { return salidaCantidad.get(); }
    public double getSalidaCostoUnitario() { return salidaCostoUnitario.get(); }
    public double getSalidaCostoTotal() { return salidaCostoTotal.get(); }
    public int getSaldoCantidad() { return saldoCantidad.get(); }
    public double getSaldoCostoPromedio() { return saldoCostoPromedio.get(); }
    public double getSaldoValorTotal() { return saldoValorTotal.get(); }

    public void setFecha(String fecha) { this.fecha.set(fecha); }
    public void setDetalle(String detalle) { this.detalle.set(detalle); }
    public void setEntradaCantidad(int cantidad) { this.entradaCantidad.set(cantidad); }
    public void setEntradaCostoUnitario(double costo) { this.entradaCostoUnitario.set(costo); }
    public void setEntradaCostoTotal(double total) { this.entradaCostoTotal.set(total); }
    public void setSalidaCantidad(int cantidad) { this.salidaCantidad.set(cantidad); }
    public void setSalidaCostoUnitario(double costo) { this.salidaCostoUnitario.set(costo); }
    public void setSalidaCostoTotal(double total) { this.salidaCostoTotal.set(total); }
    public void setSaldoCantidad(int cantidad) { this.saldoCantidad.set(cantidad); }
    public void setSaldoCostoPromedio(double promedio) { this.saldoCostoPromedio.set(promedio); }
    public void setSaldoValorTotal(double total) { this.saldoValorTotal.set(total); }
}