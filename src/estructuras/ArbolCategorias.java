package estructuras;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

public class ArbolCategorias {

    public static class NodoCategoria {
        public final String nombre;
        public final LinkedHashMap<String, NodoCategoria> hijos = new LinkedHashMap<>();
        public NodoCategoria(String nombre) { this.nombre = nombre; }
        @Override public String toString() { return nombre; }
    }

    private final NodoCategoria raiz = new NodoCategoria("Categorias");

    public NodoCategoria getRaiz() { return raiz; }

    public void insertar(String[] ruta) {
        NodoCategoria actual = raiz;
        for (String seg : ruta) {
            if (seg == null || seg.isEmpty()) continue;
            actual = actual.hijos.computeIfAbsent(seg, NodoCategoria::new);
        }
    }

    public List<NodoCategoria> getHijos(NodoCategoria nodo) {
        return new ArrayList<>(nodo.hijos.values());
    }
}
