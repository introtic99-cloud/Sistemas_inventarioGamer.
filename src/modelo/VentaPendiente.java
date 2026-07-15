package modelo;


public class VentaPendiente {

  
    public static final int PRIORIDAD_URGENTE    = 1;
    public static final int PRIORIDAD_NORMAL     = 2;
    public static final int PRIORIDAD_PROGRAMADA = 3;

    public final int turno;
    public final Producto producto;
    public final int cantidad;
    public final int prioridad;

    public VentaPendiente(int turno, Producto producto, int cantidad, int prioridad) {
        this.turno = turno;
        this.producto = producto;
        this.cantidad = cantidad;
        this.prioridad = prioridad;
    }
    public static String etiquetaPrioridad(int prioridad) {
        switch (prioridad) {
            case PRIORIDAD_URGENTE:    return "1 - urgente";
            case PRIORIDAD_NORMAL:     return "2 - normal";
            case PRIORIDAD_PROGRAMADA: return "3 - programada";
            default:                   return String.valueOf(prioridad);
        }
    }

    public String etiquetaPrioridad() { return etiquetaPrioridad(prioridad); }

    @Override
    public String toString() {
        return "Turno #" + turno + " | " + producto.nombre + " x" + cantidad + " | " + etiquetaPrioridad();
    }
}
