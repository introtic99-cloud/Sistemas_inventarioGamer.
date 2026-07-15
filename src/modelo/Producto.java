package modelo;

import java.util.ArrayList;

public class Producto {
    public String nombre;
    public String categoria;
    public String plataforma; 
    public int cantidad;
    public double precioUnitario;
    public ArrayList<Transaccion> transacciones;

    public Producto(String nombre, String categoria, String plataforma,
                    int cantidad, double precioUnitario) {
        this.nombre = nombre;
        this.categoria = categoria;
        this.plataforma = plataforma;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
        this.transacciones = new ArrayList<>();
    }

    public double valorTotal() {
        return cantidad * precioUnitario;
    }

    public int totalVendido() {
        int total = 0;
        for (Transaccion t : transacciones) {
            if ("venta".equals(t.tipo)) total += t.cantidad;
        }
        return total;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
