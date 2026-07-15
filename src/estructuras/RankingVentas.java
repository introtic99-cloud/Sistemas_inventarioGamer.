package estructuras;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import modelo.Producto;

public class RankingVentas {

    public static final int MIN_VENTAS_RANKING = 30;

    private final TreeMap<Integer, List<Producto>> mapa = new TreeMap<>(Comparator.reverseOrder());

    public void actualizar(Producto p) {
        Iterator<Map.Entry<Integer, List<Producto>>> it = mapa.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<Integer, List<Producto>> e = it.next();
            e.getValue().removeIf(x -> x.nombre.equals(p.nombre));
            if (e.getValue().isEmpty()) it.remove();
        }
        mapa.computeIfAbsent(p.totalVendido(), k -> new ArrayList<>()).add(p);
    }

    public List<Producto> getTop(int k) {
        List<Producto> out = new ArrayList<>();
        for (List<Producto> bucket : mapa.values()) {
            for (Producto p : bucket) {
                if (out.size() >= k) return out;
                out.add(p);
            }
        }
        return out;
    }

    public List<String> getCategoriasRankeables() {
        List<String> categorias = new ArrayList<>();
        for (List<Producto> bucket : mapa.values()) {
            for (Producto p : bucket) {
                if (p.totalVendido() >= MIN_VENTAS_RANKING && !categorias.contains(p.categoria)) {
                    categorias.add(p.categoria);
                }
            }
        }
        return categorias;
    }

    public List<Producto> getTopPorCategoria(String categoria, int k) {
        List<Producto> out = new ArrayList<>();
        for (List<Producto> bucket : mapa.values()) {
            for (Producto p : bucket) {
                if (p.totalVendido() < MIN_VENTAS_RANKING) continue;
                if (categoria != null && !categoria.equals(p.categoria)) continue;
                if (out.size() >= k) return out;
                out.add(p);
            }
        }
        return out;
    }

    public Map<String, List<Producto>> getTopPorTodasLasCategorias(int kPorCategoria) {
        Map<String, List<Producto>> resultado = new LinkedHashMap<>();
        for (List<Producto> bucket : mapa.values()) {
            for (Producto p : bucket) {
                if (p.totalVendido() < MIN_VENTAS_RANKING) continue;
                List<Producto> lista = resultado.computeIfAbsent(p.categoria, c -> new ArrayList<>());
                if (lista.size() < kPorCategoria) lista.add(p);
            }
        }
        return resultado;
    }
}
