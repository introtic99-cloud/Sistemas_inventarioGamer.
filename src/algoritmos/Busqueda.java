package algoritmos;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import modelo.Producto;

public final class Busqueda {

   private Busqueda() {}
 
    public static Producto binariaPorNombre(List<Producto> lista, String nombre) {
        int lo = 0, hi = lista.size() - 1;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            int c = lista.get(mid).nombre.compareToIgnoreCase(nombre);
            if (c == 0) return lista.get(mid);
            if (c < 0) lo = mid + 1; else hi = mid - 1;
        }
        return null;
    }
 
    public static List<Producto> porRangoPrecio(List<Producto> lista, double min, double max) {
        List<Producto> orden = new ArrayList<>(lista);
        orden.sort(Comparator.comparingDouble(p -> p.precioUnitario));
        List<Producto> out = new ArrayList<>();
        for (Producto p : orden) {
            if (p.precioUnitario >= min && p.precioUnitario <= max) out.add(p);
            else if (p.precioUnitario > max) break;
        }
        return out;
    }
 

    public static final class ResultadoBinariaCorregida {
        public final Producto exacto;
        public final List<Producto> sugerencias;
        public final int comparaciones;
        public final boolean encontradoExacto;
 
        public ResultadoBinariaCorregida(Producto exacto, List<Producto> sugerencias,
                                          int comparaciones, boolean encontradoExacto) {
            this.exacto = exacto;
            this.sugerencias = sugerencias;
            this.comparaciones = comparaciones;
            this.encontradoExacto = encontradoExacto;
        }
    }
 
    
    public static ResultadoBinariaCorregida binariaPorNombreConCorreccion(
            List<Producto> lista, String nombre, int maxDistancia) {
 
        int n = lista.size();
        int lo = 0, hi = n - 1;
        int comparaciones = 0;
 
        while (lo <= hi) {
            comparaciones++;
            int mid = (lo + hi) >>> 1;
            int c = lista.get(mid).nombre.compareToIgnoreCase(nombre);
            if (c == 0) {
                return new ResultadoBinariaCorregida(lista.get(mid), new ArrayList<>(), comparaciones, true);
            }
            if (c < 0) lo = mid + 1; else hi = mid - 1;
        }
        int posInsercion = lo; 
 
        int radio = Math.max(10, (int) Math.sqrt(Math.max(n, 1)) + 5);
        int desde = Math.max(0, posInsercion - radio);
        int hasta = Math.min(n, posInsercion + radio);
        List<Producto> ventana = n == 0 ? new ArrayList<>() : lista.subList(desde, hasta);
 
        List<Producto> sugerencias = candidatosPorLevenshtein(ventana, nombre, maxDistancia);
        if (sugerencias.isEmpty()) {
            sugerencias = candidatosPorLevenshtein(lista, nombre, maxDistancia);
        }
        return new ResultadoBinariaCorregida(null, sugerencias, comparaciones, false);
    }
 
    private static List<Producto> candidatosPorLevenshtein(List<Producto> productos, String query, int maxDistancia) {
        String q = query.toLowerCase();
        List<Producto> cand = new ArrayList<>();
        for (Producto p : productos) {
            int d = levenshtein(p.nombre.toLowerCase(), q);
            if (d <= maxDistancia) cand.add(p);
        }
        cand.sort(Comparator.comparingInt(p -> levenshtein(p.nombre.toLowerCase(), q)));
        return cand;
    }
 
    public static List<Producto> fuzzy(List<Producto> productos, String query, int maxDistancia) {
        List<Producto> out = new ArrayList<>();
        String q = query.toLowerCase();
        for (Producto p : productos) {
            if (p.nombre.toLowerCase().startsWith(q)) out.add(p);
        }
        if (!out.isEmpty()) return out;
 
        List<Producto> cand = new ArrayList<>();
        for (Producto p : productos) {
            int d = levenshtein(p.nombre.toLowerCase(), q);
            if (d <= maxDistancia) cand.add(p);
        }
        cand.sort(Comparator.comparingInt(p -> levenshtein(p.nombre.toLowerCase(), q)));
        return cand;
    }
 
    public static int levenshtein(String a, String b) {
        int n = a.length(), m = b.length();
        if (n == 0) return m;
        if (m == 0) return n;
        int[] prev = new int[m + 1];
        int[] cur = new int[m + 1];
        for (int j = 0; j <= m; j++) prev[j] = j;
        for (int i = 1; i <= n; i++) {
            cur[0] = i;
            for (int j = 1; j <= m; j++) {
                int costo = a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1;
                cur[j] = Math.min(Math.min(cur[j - 1] + 1, prev[j] + 1), prev[j - 1] + costo);
            }
            int[] tmp = prev; prev = cur; cur = tmp;
        }
        return prev[m];
    }
}
