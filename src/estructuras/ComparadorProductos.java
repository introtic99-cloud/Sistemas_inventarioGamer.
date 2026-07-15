package estructuras;

import modelo.Producto;

public class ComparadorProductos {

    public final Producto[] slots = new Producto[3];

    public boolean agregar(Producto p) {
        for (int i = 0; i < slots.length; i++) {
            if (slots[i] == null) { slots[i] = p; return true; }
        }
        return false;
    }

    public void limpiar() {
        for (int i = 0; i < slots.length; i++) slots[i] = null;
    }

    /** Genera la tabla de comparacion (filas = criterios, columnas = productos). */
    public String[][] generarTablaComparacion() {
        String[] criterios = {
            "Nombre", "Precio", "Stock", "Plataforma",
            "Total de ventas vendido", "Precio/Stock"
        };
        String[][] tabla = new String[criterios.length][4];
        for (int i = 0; i < criterios.length; i++) tabla[i][0] = criterios[i];

        for (int c = 0; c < 3; c++) {
            Producto p = slots[c];
            if (p == null) {
                for (int i = 0; i < criterios.length; i++) tabla[i][c + 1] = "-";
                continue;
            }
            double rel = p.cantidad == 0 ? 0 : p.precioUnitario / p.cantidad;
            tabla[0][c + 1] = p.nombre;
            tabla[1][c + 1] = String.format("S/ %.2f", p.precioUnitario);
            tabla[2][c + 1] = String.valueOf(p.cantidad);
            tabla[3][c + 1] = p.plataforma;
            tabla[4][c + 1] = String.valueOf(p.totalVendido());
            tabla[5][c + 1] = String.format("%.2f", rel);
        }
        return tabla;
    }
}
