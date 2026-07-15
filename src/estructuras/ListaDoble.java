package estructuras;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

import modelo.Producto;

public class ListaDoble implements Iterable<Producto> {

    private static class Nodo {
        Producto valor;
        Nodo prev, next;
        Nodo(Producto v) { this.valor = v; }
    }

    private Nodo cabeza, cola;
    private final HashMap<String, Nodo> indice = new HashMap<>();

    public boolean insertar(Producto p) {
        if (indice.containsKey(p.nombre)) return false;
        Nodo n = new Nodo(p);
        if (cabeza == null) {
            cabeza = cola = n;
        } else {
            n.prev = cola;
            cola.next = n;
            cola = n;
        }
        indice.put(p.nombre, n);
        return true;
    }

    public Producto eliminar(String nombre) {
        Nodo n = indice.remove(nombre);
        if (n == null) return null;
        if (n.prev != null) n.prev.next = n.next; else cabeza = n.next;
        if (n.next != null) n.next.prev = n.prev; else cola = n.prev;
        return n.valor;
    }

    public Producto obtener(String nombre) {
        Nodo n = indice.get(nombre);
        return n == null ? null : n.valor;
    }

    public boolean contiene(String nombre) { return indice.containsKey(nombre); }

    public int tamanio() { return indice.size(); }

    public List<Producto> aLista() {
        List<Producto> out = new ArrayList<>(indice.size());
        for (Producto p : this) out.add(p);
        return out;
    }

    @Override
    public Iterator<Producto> iterator() {
        return new Iterator<Producto>() {
            Nodo cur = cabeza;
            @Override public boolean hasNext() { return cur != null; }
            @Override public Producto next() {
                if (cur == null) throw new NoSuchElementException();
                Producto v = cur.valor; cur = cur.next; return v;
            }
        };
    }
}
