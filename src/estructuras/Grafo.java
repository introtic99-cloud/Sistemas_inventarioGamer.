package estructuras;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Grafo {

    private final Map<String, LinkedHashSet<String>> ady = new HashMap<>();

    public void agregarNodo(String n) { ady.computeIfAbsent(n, k -> new LinkedHashSet<>()); }
    public void eliminarNodo(String n) {
        ady.remove(n);
        for (Set<String> s : ady.values()) s.remove(n);
    }

    public void conectar(String a, String b) {
        if (a.equals(b)) return;
        agregarNodo(a); agregarNodo(b);
        ady.get(a).add(b); ady.get(b).add(a);
    }

    public void desconectar(String a, String b) {
        if (ady.containsKey(a)) ady.get(a).remove(b);
        if (ady.containsKey(b)) ady.get(b).remove(a);
    }

    public Set<String> vecinos(String n) {
        return ady.getOrDefault(n, new LinkedHashSet<>());
    }

    public Set<String> nodos() { return ady.keySet(); }

    public boolean tieneRelacionCircular(String origen, String destino) {
        if (!ady.containsKey(origen) || !ady.containsKey(destino)) return false;
   
        Set<String> visit = new HashSet<>();
        Deque<String> pila = new ArrayDeque<>();
        pila.push(origen);
        visit.add(origen);
        while (!pila.isEmpty()) {
            String cur = pila.pop();
            for (String v : ady.getOrDefault(cur, new LinkedHashSet<>())) {
       
                if (cur.equals(origen) && v.equals(destino)) continue;
                if (cur.equals(destino) && v.equals(origen)) continue;
                if (v.equals(destino)) return true;
                if (visit.add(v)) pila.push(v);
            }
        }
        return false;
    }
    public List<String> recomendar(String n) {
        List<String> out = new ArrayList<>();
        Set<String> directos = vecinos(n);
        Set<String> ya = new HashSet<>(directos); ya.add(n);
        for (String v : directos) {
            for (String vv : vecinos(v)) {
                if (!ya.contains(vv)) { out.add(vv); ya.add(vv); }
            }
        }
        return out;
    }
}
