package ug.kardex.models;

public class Movimiento {
    private int id;
    private int productoId;
    private int bodegaId;
    private String fecha;
    private String tipo;
    private String detalle;
    private int cantidad;

    public int getId() { return id; }
    public int getProductoId() { return productoId; }
    public int getBodegaId() { return bodegaId; }
    public String getFecha() { return fecha; }
    public String getTipo() { return tipo; }
    public String getDetalle() { return detalle; }
    public int getCantidad() { return cantidad; }

    public void setId(int id) { this.id = id; }
    public void setProductoId(int productoId) { this.productoId = productoId; }
    public void setBodegaId(int bodegaId) { this.bodegaId = bodegaId; }
    public void setFecha(String fecha) { this.fecha = fecha; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public void setDetalle(String detalle) { this.detalle = detalle; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }
}