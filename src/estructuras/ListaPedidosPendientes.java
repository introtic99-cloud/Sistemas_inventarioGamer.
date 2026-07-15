package estructuras;

import java.util.ArrayList;
import java.util.List;

import modelo.PedidoReposicion;


public class ListaPedidosPendientes {

    private static class Nodo {
        PedidoReposicion valor;
        Nodo sig;
        Nodo(PedidoReposicion v) { this.valor = v; }
    }

    private Nodo cabeza;
    private int tamanio = 0;

    public int tamanio() { return tamanio; }
    public boolean estaVacia() { return cabeza == null; }

    public void insertarAlFinal(PedidoReposicion p) {
        Nodo nuevo = new Nodo(p);
        if (cabeza == null) {
            cabeza = nuevo;
        } else {
            Nodo actual = cabeza;
            while (actual.sig != null) actual = actual.sig;
            actual.sig = nuevo;
        }
        tamanio++;
    }

    public PedidoReposicion buscar(int idPedido) {
        Nodo actual = cabeza;
        while (actual != null) {
            if (actual.valor.idPedido == idPedido) return actual.valor;
            actual = actual.sig;
        }
        return null;
    }

    public boolean eliminar(int idPedido) {
        if (cabeza == null) return false;

        if (cabeza.valor.idPedido == idPedido) {
            cabeza = cabeza.sig;
            tamanio--;
            return true;
        }

        Nodo anterior = cabeza;
        while (anterior.sig != null && anterior.sig.valor.idPedido != idPedido) {
            anterior = anterior.sig;
        }
        if (anterior.sig == null) return false; 

        anterior.sig = anterior.sig.sig; 
        tamanio--;
        return true;
    }

  
    public void ordenarPorPrioridad() {
        if (cabeza == null) return;
        boolean intercambio;
        do {
            intercambio = false;
            Nodo actual = cabeza;
            while (actual.sig != null) {
                if (actual.valor.prioridad > actual.sig.valor.prioridad) {
                    PedidoReposicion tmp = actual.valor;
                    actual.valor = actual.sig.valor;
                    actual.sig.valor = tmp;
                    intercambio = true;
                }
                actual = actual.sig;
            }
        } while (intercambio);
    }

    public List<PedidoReposicion> aLista() {
        List<PedidoReposicion> out = new ArrayList<>(tamanio);
        Nodo actual = cabeza;
        while (actual != null) {
            out.add(actual.valor);
            actual = actual.sig;
        }
        return out;
    }
}
