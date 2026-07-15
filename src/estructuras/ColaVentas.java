package estructuras;

import java.util.ArrayList;
import java.util.List;

import modelo.VentaPendiente;


public class ColaVentas {

    public static final int NIVELES = 3; 
    private static class Nodo {
        VentaPendiente valor;
        Nodo sig;
        Nodo(VentaPendiente v) { this.valor = v; }
    }

    private final Nodo[] frente   = new Nodo[NIVELES + 1];
    private final Nodo[] finalCola = new Nodo[NIVELES + 1];
    private final int[]  tamanioPorNivel = new int[NIVELES + 1];

    private int tamanio = 0;
    private int correlativoTurno = 1;

    public int tamanio() { return tamanio; }
    public boolean estaVacia() { return tamanio == 0; }

    public int tamanioPorNivel(int prioridad) {
        if (prioridad < 1 || prioridad > NIVELES) return 0;
        return tamanioPorNivel[prioridad];
    }

    public int siguienteTurno() { return correlativoTurno++; }

    public void encolar(VentaPendiente v) {
        int nivel = normalizarNivel(v.prioridad);
        Nodo nuevo = new Nodo(v);
        if (frente[nivel] == null) {
            frente[nivel] = finalCola[nivel] = nuevo;
        } else {
            finalCola[nivel].sig = nuevo;
            finalCola[nivel] = nuevo;
        }
        tamanioPorNivel[nivel]++;
        tamanio++;
    }

    public VentaPendiente desencolar() {
        for (int nivel = 1; nivel <= NIVELES; nivel++) {
            if (frente[nivel] != null) {
                VentaPendiente v = frente[nivel].valor;
                frente[nivel] = frente[nivel].sig;
                if (frente[nivel] == null) finalCola[nivel] = null;
                tamanioPorNivel[nivel]--;
                tamanio--;
                return v;
            }
        }
        return null;
    }

    public VentaPendiente primero() {
        for (int nivel = 1; nivel <= NIVELES; nivel++) {
            if (frente[nivel] != null) return frente[nivel].valor;
        }
        return null;
    }

    public List<VentaPendiente> listarEnOrdenDeAtencion() {
        List<VentaPendiente> out = new ArrayList<>(tamanio);
        for (int nivel = 1; nivel <= NIVELES; nivel++) {
            Nodo cur = frente[nivel];
            while (cur != null) { out.add(cur.valor); cur = cur.sig; }
        }
        return out;
    }

    private int normalizarNivel(int prioridad) {
        if (prioridad < 1) return 1;
        if (prioridad > NIVELES) return NIVELES;
        return prioridad;
    }
}
