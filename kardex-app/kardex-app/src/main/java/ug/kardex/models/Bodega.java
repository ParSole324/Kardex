package ug.kardex.models;

public class Bodega {
    private int id;
    private String nombre;
    private String direccion;
    private String contacto;

    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public String getDireccion() { return direccion; }
    public String getContacto() { return contacto; }

    public void setId(int id) { this.id = id; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
    public void setContacto(String contacto) { this.contacto = contacto; }

    @Override
    public String toString() {
        return nombre;
    }
}