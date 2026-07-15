package estructuras;

import java.util.ArrayList;
import java.util.List;


public class ArbolBinario<T> {

    public static class Nodo<T> {
        public T valor;
        public Nodo<T> izq, der;
        public Nodo(T valor) { this.valor = valor; }
    }

    private Nodo<T> raiz;

    public Nodo<T> getRaiz() { return raiz; }
    public boolean estaVacio() { return raiz == null; }

    public Nodo<T> establecerRaiz(T valor) {
        raiz = new Nodo<>(valor);
        return raiz;
    }

    public Nodo<T> insertarIzquierdo(Nodo<T> padre, T valor) {
        Nodo<T> nuevo = new Nodo<>(valor);
        padre.izq = nuevo;
        return nuevo;
    }

    public Nodo<T> insertarDerecho(Nodo<T> padre, T valor) {
        Nodo<T> nuevo = new Nodo<>(valor);
        padre.der = nuevo;
        return nuevo;
    }

    public int altura() { return altura(raiz); }
    private int altura(Nodo<T> n) {
        if (n == null) return 0;
        return 1 + Math.max(altura(n.izq), altura(n.der));
    }

    public int contarNodos() { return contarNodos(raiz); }
    private int contarNodos(Nodo<T> n) {
        if (n == null) return 0;
        return 1 + contarNodos(n.izq) + contarNodos(n.der);
    }

    
    //  RECORRIDOS fundamentales
    

    /** Preorden: Raíz -> Izquierda -> Derecha. */
    public List<T> preorden() {
        List<T> out = new ArrayList<>();
        preorden(raiz, out);
        return out;
    }
    private void preorden(Nodo<T> n, List<T> out) {
        if (n == null) return;
        out.add(n.valor);
        preorden(n.izq, out);
        preorden(n.der, out);
    }

    /** Inorden: Izquierda -> Raíz -> Derecha. */
    public List<T> inorden() {
        List<T> out = new ArrayList<>();
        inorden(raiz, out);
        return out;
    }
    private void inorden(Nodo<T> n, List<T> out) {
        if (n == null) return;
        inorden(n.izq, out);
        out.add(n.valor);
        inorden(n.der, out);
    }

    /** Postorden: Izquierda -> Derecha -> Raíz. */
    public List<T> postorden() {
        List<T> out = new ArrayList<>();
        postorden(raiz, out);
        return out;
    }
    private void postorden(Nodo<T> n, List<T> out) {
        if (n == null) return;
        postorden(n.izq, out);
        postorden(n.der, out);
        out.add(n.valor);
    }
}
