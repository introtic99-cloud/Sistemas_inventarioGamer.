package estructuras;

import java.util.HashMap;
import java.util.Map;

import modelo.Producto;


public class MatrizAlmacen {

    public static final int ESTANTES = 5;     
    public static final int POSICIONES = 8;   

    public static class Ubicacion {
        public final int fila, columna;
        public Ubicacion(int fila, int columna) { this.fila = fila; this.columna = columna; }
        @Override public String toString() { return "Estante " + fila + ", Posición " + columna; }
    }

    private final Producto[][] celdas = new Producto[ESTANTES][POSICIONES];
    private final Map<String, Ubicacion> indice = new HashMap<>();

    public int estantes() { return ESTANTES; }
    public int posiciones() { return POSICIONES; }

    public Producto celda(int fila, int col) {
        validarCoordenadas(fila, col);
        return celdas[fila][col];
    }

    public boolean ocupada(int fila, int col) {
        validarCoordenadas(fila, col);
        return celdas[fila][col] != null;
    }

    public boolean asignar(int fila, int col, Producto p) {
        validarCoordenadas(fila, col);
        if (celdas[fila][col] != null) return false;        
        if (indice.containsKey(p.nombre)) return false;       
        celdas[fila][col] = p;
        indice.put(p.nombre, new Ubicacion(fila, col));
        return true;
    }
    public Producto liberar(int fila, int col) {
        validarCoordenadas(fila, col);
        Producto p = celdas[fila][col];
        if (p == null) return null;
        celdas[fila][col] = null;
        indice.remove(p.nombre);
        return p;
    }

    public Ubicacion ubicacionDe(String nombre) {
        return indice.get(nombre);
    }

    public int celdasOcupadas() { return indice.size(); }

    public int capacidadTotal() { return ESTANTES * POSICIONES; }

    private void validarCoordenadas(int fila, int col) {
        if (fila < 0 || fila >= ESTANTES || col < 0 || col >= POSICIONES) {
            throw new IndexOutOfBoundsException(
                "Ubicación fuera de rango: estante=" + fila + ", posición=" + col);
        }
    }
}
