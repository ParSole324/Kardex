package ug.kardex.models;

public class MovimientoTemporal {

    private String productoNombre;
    private String bodegaNombre;
    private String tipo;
    private int cantidad;
    private String detalle;
    private Movimiento movimientoOriginal;

    public MovimientoTemporal(Movimiento movimiento, String productoNombre, String bodegaNombre) {
        this.movimientoOriginal = movimiento;
        this.productoNombre = productoNombre;
        this.bodegaNombre = bodegaNombre;
        this.tipo = movimiento.getTipo();
        this.cantidad = movimiento.getCantidad();
        this.detalle = movimiento.getDetalle();
    }

    public String getProductoNombre() { return productoNombre; }
    public String getBodegaNombre() { return bodegaNombre; }
    public String getTipo() { return tipo; }
    public int getCantidad() { return cantidad; }
    public String getDetalle() { return detalle; }
    public Movimiento getMovimientoOriginal() { return movimientoOriginal; }
}