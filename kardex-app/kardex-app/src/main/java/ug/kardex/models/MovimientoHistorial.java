package ug.kardex.models;

public class MovimientoHistorial {

    private String fecha;
    private String productoNombre;
    private String bodegaNombre;
    private String tipo;
    private int cantidad;
    private String detalle;

    public String getFecha() { return fecha; }
    public String getProductoNombre() { return productoNombre; }
    public String getBodegaNombre() { return bodegaNombre; }
    public String getTipo() { return tipo; }
    public int getCantidad() { return cantidad; }
    public String getDetalle() { return detalle; }

    public void setFecha(String fecha) { this.fecha = fecha; }
    public void setProductoNombre(String productoNombre) { this.productoNombre = productoNombre; }
    public void setBodegaNombre(String bodegaNombre) { this.bodegaNombre = bodegaNombre; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }
    public void setDetalle(String detalle) { this.detalle = detalle; }
}