package estructuras;

import modelo.Proveedor;

public class CatalogoProveedores {

    public static final int CAPACIDAD = 20;

    private final Proveedor[] datos = new Proveedor[CAPACIDAD];
    private int cantidad = 0;

    public boolean insertar(Proveedor p) {
        if (cantidad >= CAPACIDAD) return false;        
        if (buscarIndice(p.codigo) >= 0) return false;    
        for (int i = 0; i < CAPACIDAD; i++) {
            if (datos[i] == null) {
                datos[i] = p;
                cantidad++;
                return true;
            }
        }
        return false;
    }
    public Proveedor leer(String codigo) {
        int i = buscarIndice(codigo);
        return i < 0 ? null : datos[i];
    }

    public boolean actualizar(String codigo, String nuevoTelefono, double nuevaCalificacion) {
        int i = buscarIndice(codigo);
        if (i < 0) return false;
        datos[i].telefono = nuevoTelefono;
        datos[i].calificacion = nuevaCalificacion;
        return true;
    }

    public boolean eliminar(String codigo) {
        int i = buscarIndice(codigo);
        if (i < 0) return false;
        datos[i] = null;
        cantidad--;
        return true;
    }

    public java.util.List<Proveedor> listar() {
        java.util.List<Proveedor> out = new java.util.ArrayList<>(cantidad);
        for (int i = 0; i < CAPACIDAD; i++) {
            if (datos[i] != null) out.add(datos[i]);
        }
        return out;
    }

    public boolean estaLleno() { return cantidad >= CAPACIDAD; }

    public int cantidad() { return cantidad; }

    private int buscarIndice(String codigo) {
        for (int i = 0; i < CAPACIDAD; i++) {
            if (datos[i] != null && datos[i].codigo.equalsIgnoreCase(codigo)) return i;
        }
        return -1;
    }
}
