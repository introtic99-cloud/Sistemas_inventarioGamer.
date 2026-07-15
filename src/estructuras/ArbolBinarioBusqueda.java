package estructuras;

import java.util.ArrayList;
import java.util.List;

import modelo.Producto;


public class ArbolBinarioBusqueda {

    public static class NodoABB {
        public Producto valor;
        public NodoABB izq, der;
        public NodoABB(Producto valor) { this.valor = valor; }
    }

    private NodoABB raiz;
    private int tamanio = 0;

    public NodoABB getRaiz() { return raiz; }
    public int tamanio() { return tamanio; }
    public boolean estaVacio() { return raiz == null; }

    public int altura() { return altura(raiz); }
    private int altura(NodoABB n) {
        if (n == null) return 0;
        return 1 + Math.max(altura(n.izq), altura(n.der));
    }

    public boolean insertar(Producto p) {
        int antes = tamanio;
        raiz = insertar(raiz, p);
        return tamanio > antes;
    }

    private NodoABB insertar(NodoABB n, Producto p) {
        if (n == null) {
            tamanio++;
            return new NodoABB(p);
        }
        int cmp = p.nombre.compareToIgnoreCase(n.valor.nombre);
        if (cmp < 0) n.izq = insertar(n.izq, p);
        else if (cmp > 0) n.der = insertar(n.der, p);
        return n;
    }
   
    public Producto buscar(String nombre) {
        NodoABB actual = raiz;
        while (actual != null) {
            int cmp = nombre.compareToIgnoreCase(actual.valor.nombre);
            if (cmp == 0) return actual.valor;
            actual = (cmp < 0) ? actual.izq : actual.der;
        }
        return null;
    }

    public static class ResultadoBusqueda {
        public final Producto producto;
        public final int comparaciones;
        public final List<String> camino; 
        public ResultadoBusqueda(Producto producto, int comparaciones, List<String> camino) {
            this.producto = producto; this.comparaciones = comparaciones; this.camino = camino;
        }
    }

    public ResultadoBusqueda buscarConTrazo(String nombre) {
        List<String> camino = new ArrayList<>();
        NodoABB actual = raiz;
        int pasos = 0;
        while (actual != null) {
            pasos++;
            camino.add(actual.valor.nombre);
            int cmp = nombre.compareToIgnoreCase(actual.valor.nombre);
            if (cmp == 0) return new ResultadoBusqueda(actual.valor, pasos, camino);
            actual = (cmp < 0) ? actual.izq : actual.der;
        }
        return new ResultadoBusqueda(null, pasos, camino);
    }

    public boolean eliminar(String nombre) {
        int antes = tamanio;
        raiz = eliminar(raiz, nombre);
        return tamanio < antes;
    }

    private NodoABB eliminar(NodoABB n, String nombre) {
        if (n == null) return null;
        int cmp = nombre.compareToIgnoreCase(n.valor.nombre);
        if (cmp < 0) { n.izq = eliminar(n.izq, nombre); return n; }
        if (cmp > 0) { n.der = eliminar(n.der, nombre); return n; }

        tamanio--;
        if (n.izq == null) return n.der;
        if (n.der == null) return n.izq;

        NodoABB sucesor = n.der;
        while (sucesor.izq != null) sucesor = sucesor.izq;
        n.valor = sucesor.valor;
        n.der = eliminar(n.der, sucesor.valor.nombre);
        return n;
    }

  
    public List<Producto> preorden() {
        List<Producto> out = new ArrayList<>();
        preorden(raiz, out);
        return out;
    }
    private void preorden(NodoABB n, List<Producto> out) {
        if (n == null) return;
        out.add(n.valor);
        preorden(n.izq, out);
        preorden(n.der, out);
    }

    public List<Producto> inorden() {
        List<Producto> out = new ArrayList<>();
        inorden(raiz, out);
        return out;
    }
    private void inorden(NodoABB n, List<Producto> out) {
        if (n == null) return;
        inorden(n.izq, out);
        out.add(n.valor);
        inorden(n.der, out);
    }

    public List<Producto> postorden() {
        List<Producto> out = new ArrayList<>();
        postorden(raiz, out);
        return out;
    }
    private void postorden(NodoABB n, List<Producto> out) {
        if (n == null) return;
        postorden(n.izq, out);
        postorden(n.der, out);
        out.add(n.valor);
    }

    public void limpiar() { raiz = null; tamanio = 0; }
}
