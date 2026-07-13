package ug.kardex.models;

public class Producto {
    private int id;
    private String codigo;
    private String nombre;
    private String marca;
    private String categoria;
    private double costoUnitario;
    private int totalStock;
    private int unidadesPorPaquete;
    private boolean archivado;

    public int getId() { return id; }
    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public String getMarca() { return marca; }
    public String getCategoria() { return categoria; }
    public double getCostoUnitario() { return costoUnitario; }
    public int getTotalStock() { return totalStock; }
    public int getUnidadesPorPaquete() { return unidadesPorPaquete; }
    public boolean isArchivado() { return archivado; }

    public void setId(int id) { this.id = id; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setMarca(String marca) { this.marca = marca; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public void setCostoUnitario(double costoUnitario) { this.costoUnitario = costoUnitario; }
    public void setTotalStock(int totalStock) { this.totalStock = totalStock; }
    public void setUnidadesPorPaquete(int unidadesPorPaquete) { this.unidadesPorPaquete = unidadesPorPaquete; }
    public void setArchivado(boolean archivado) { this.archivado = archivado; }

    @Override
    public String toString() {
        return nombre;
    }
}