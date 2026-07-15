package modelo;


public class Proveedor {
    public String codigo;       
    public String nombre;      
    public String categoria;   
    public String telefono;
    public double calificacion; 

    public Proveedor(String codigo, String nombre, String categoria, String telefono, double calificacion) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.categoria = categoria;
        this.telefono = telefono;
        this.calificacion = calificacion;
    }
    @Override
    public String toString() {
        return codigo + " - " + nombre;
    }
}
