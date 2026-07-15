package modelo;

import java.time.LocalDateTime;

public class Transaccion {
    public String tipo; 
    public int cantidad;
    public double precioUnitario;
    public LocalDateTime fecha;

    public Transaccion(String tipo, int cantidad, double precioUnitario) {
        this.tipo = tipo;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
        this.fecha = LocalDateTime.now();
    }

    @Override
    public String toString() {
        return fecha + " | " + tipo + " | " + cantidad + " u | S/ " + precioUnitario;
    }
}
