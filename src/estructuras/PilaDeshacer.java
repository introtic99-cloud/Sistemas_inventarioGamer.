package estructuras;

import modelo.Producto;


public class PilaDeshacer {

    private static class Nodo {
        Producto valor;
        Nodo sig;
        Nodo(Producto v) { this.valor = v; }
    }

    private Nodo tope;
    private int tamanio = 0;

    public int tamanio() { return tamanio; }
    public boolean estaVacia() { return tope == null; }

    public void apilar(Producto p) {
        Nodo nuevo = new Nodo(p);
        nuevo.sig = tope;
        tope = nuevo;
        tamanio++;
    }
    public Producto desapilar() {
        if (tope == null) return null;
        Producto v = tope.valor;
        tope = tope.sig;
        tamanio--;
        return v;
    }

    public Producto tope() {
        return tope == null ? null : tope.valor;
    }
}
