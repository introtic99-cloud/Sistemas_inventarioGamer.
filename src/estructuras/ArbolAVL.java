package estructuras;

import java.util.ArrayList;
import java.util.List;

import modelo.Producto;


public class ArbolAVL {

    public static class NodoAVL {
        public Producto valor;
        public NodoAVL izq, der;
        public int altura = 1;
        public NodoAVL(Producto v) { this.valor = v; }
    }

    public static class EventoRotacion {
        public final String tipo;          
        public final String nodoPivote;   
        public final int factorBalance;  
        public EventoRotacion(String tipo, String nodoPivote, int factorBalance) {
            this.tipo = tipo; this.nodoPivote = nodoPivote; this.factorBalance = factorBalance;
        }
        @Override public String toString() {
            return "Rotacion " + tipo + " en nodo [" + nodoPivote + "] (factor de balance = " + factorBalance + ")";
        }
    }

    private NodoAVL raiz;
    private int tamanio = 0;

    private final List<EventoRotacion> bitacoraRotaciones = new ArrayList<>();

    private final List<EventoRotacion> ultimaOperacion = new ArrayList<>();

    public int tamanio() { return tamanio; }
    public NodoAVL getRaiz() { return raiz; }
    public List<EventoRotacion> getBitacoraRotaciones() { return bitacoraRotaciones; }
    public List<EventoRotacion> getUltimaOperacion() { return new ArrayList<>(ultimaOperacion); }
    public void limpiarBitacora() { bitacoraRotaciones.clear(); }

    public void insertar(Producto p) {
        ultimaOperacion.clear();
        int antes = tamanio;
        raiz = insertar(raiz, p);
        if (tamanio == antes) {}
    }

    public void eliminar(String nombre) {
        ultimaOperacion.clear();
        int antes = tamanio;
        raiz = eliminar(raiz, nombre);
        if (tamanio < antes) {}
    }

    public Producto buscar(String nombre) {
        NodoAVL n = raiz;
        while (n != null) {
            int c = nombre.compareToIgnoreCase(n.valor.nombre);
            if (c == 0) return n.valor;
            n = c < 0 ? n.izq : n.der;
        }
        return null;
    }

    public List<Producto> porPrefijo(String prefijo) {
        List<Producto> out = new ArrayList<>();
        porPrefijo(raiz, prefijo.toLowerCase(), out);
        return out;
    }

    public List<Producto> inOrden() {
        List<Producto> out = new ArrayList<>();
        inOrden(raiz, out);
        return out;
    }

    public List<Producto> preOrden() {
        List<Producto> out = new ArrayList<>();
        preOrden(raiz, out);
        return out;
    }

    public List<Producto> postOrden() {
        List<Producto> out = new ArrayList<>();
        postOrden(raiz, out);
        return out;
    }

    private int altura(NodoAVL n) { return n == null ? 0 : n.altura; }
    private int balance(NodoAVL n) { return n == null ? 0 : altura(n.izq) - altura(n.der); }
    private void recalcular(NodoAVL n) { n.altura = 1 + Math.max(altura(n.izq), altura(n.der)); }

    public int altura() { return altura(raiz); }

    private NodoAVL rotarDerecha(NodoAVL y) {
        NodoAVL x = y.izq; NodoAVL t = x.der;
        x.der = y; y.izq = t;
        recalcular(y); recalcular(x);
        return x;
    }

    private NodoAVL rotarIzquierda(NodoAVL x) {
        NodoAVL y = x.der; NodoAVL t = y.izq;
        y.izq = x; x.der = t;
        recalcular(x); recalcular(y);
        return y;
    }

    
    private NodoAVL balancear(NodoAVL n) {
        recalcular(n);
        int b = balance(n);
        String nombreNodo = n.valor.nombre;

        if (b > 1 && balance(n.izq) >= 0) {             
            registrarRotacion("LL (rotación simple a la derecha)", nombreNodo, b);
            return rotarDerecha(n);
        }
        if (b > 1 && balance(n.izq) < 0) {                  
            registrarRotacion("LR (doble: izquierda luego derecha)", nombreNodo, b);
            n.izq = rotarIzquierda(n.izq);
            return rotarDerecha(n);
        }
        if (b < -1 && balance(n.der) <= 0) {                
            registrarRotacion("RR (rotación simple a la izquierda)", nombreNodo, b);
            return rotarIzquierda(n);
        }
        if (b < -1 && balance(n.der) > 0) {                
            registrarRotacion("RL (doble: derecha luego izquierda)", nombreNodo, b);
            n.der = rotarDerecha(n.der);
            return rotarIzquierda(n);
        }
        return n; 
    }

    private void registrarRotacion(String tipo, String nodoPivote, int factorBalance) {
        EventoRotacion ev = new EventoRotacion(tipo, nodoPivote, factorBalance);
        bitacoraRotaciones.add(ev);
        ultimaOperacion.add(ev);
    }

    private NodoAVL insertar(NodoAVL n, Producto p) {
        if (n == null) { tamanio++; return new NodoAVL(p); }
        int c = p.nombre.compareToIgnoreCase(n.valor.nombre);
        if (c < 0) n.izq = insertar(n.izq, p);
        else if (c > 0) n.der = insertar(n.der, p);
        else return n; 
        return balancear(n);
    }

    private NodoAVL eliminar(NodoAVL n, String nombre) {
        if (n == null) return null;
        int c = nombre.compareToIgnoreCase(n.valor.nombre);
        if (c < 0) n.izq = eliminar(n.izq, nombre);
        else if (c > 0) n.der = eliminar(n.der, nombre);
        else {
            tamanio--;
            if (n.izq == null || n.der == null) {
                n = (n.izq == null) ? n.der : n.izq;
            } else {
                NodoAVL suc = n.der;
                while (suc.izq != null) suc = suc.izq;
                n.valor = suc.valor;
                tamanio++; 
                n.der = eliminar(n.der, suc.valor.nombre);
            }
        }
        return n == null ? null : balancear(n);
    }

    private void porPrefijo(NodoAVL n, String pref, List<Producto> out) {
        if (n == null) return;
        String nom = n.valor.nombre.toLowerCase();
        if (nom.compareTo(pref) >= 0) porPrefijo(n.izq, pref, out);
        if (nom.startsWith(pref)) out.add(n.valor);
        porPrefijo(n.der, pref, out);
    }

    private void inOrden(NodoAVL n, List<Producto> out) {
        if (n == null) return;
        inOrden(n.izq, out); out.add(n.valor); inOrden(n.der, out);
    }

    private void preOrden(NodoAVL n, List<Producto> out) {
        if (n == null) return;
        out.add(n.valor); preOrden(n.izq, out); preOrden(n.der, out);
    }

    private void postOrden(NodoAVL n, List<Producto> out) {
        if (n == null) return;
        postOrden(n.izq, out); postOrden(n.der, out); out.add(n.valor);
    }
}
