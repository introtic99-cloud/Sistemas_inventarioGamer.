package algoritmos;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import modelo.Producto;

public final class Ordenamiento {

    private Ordenamiento() {}

    public static void mergeSort(List<Producto> lista, Comparator<Producto> cmp) {
        if (lista.size() < 2) return;
        int mid = lista.size() / 2;
        List<Producto> izq = new ArrayList<>(lista.subList(0, mid));
        List<Producto> der = new ArrayList<>(lista.subList(mid, lista.size()));
        mergeSort(izq, cmp);
        mergeSort(der, cmp);
        int i = 0, j = 0, k = 0;
        while (i < izq.size() && j < der.size()) {
            lista.set(k++, cmp.compare(izq.get(i), der.get(j)) <= 0 ? izq.get(i++) : der.get(j++));
        }
        while (i < izq.size()) lista.set(k++, izq.get(i++));
        while (j < der.size()) lista.set(k++, der.get(j++));
    }

    public static void quickSort(List<Producto> lista, Comparator<Producto> cmp) {
        quickSort(lista, 0, lista.size() - 1, cmp);
    }

    private static void quickSort(List<Producto> a, int lo, int hi, Comparator<Producto> cmp) {
        if (lo >= hi) return;
        Producto pivote = a.get((lo + hi) >>> 1);
        int i = lo, j = hi;
        while (i <= j) {
            while (cmp.compare(a.get(i), pivote) < 0) i++;
            while (cmp.compare(a.get(j), pivote) > 0) j--;
            if (i <= j) { Producto t = a.get(i); a.set(i, a.get(j)); a.set(j, t); i++; j--; }
        }
        if (lo < j) quickSort(a, lo, j, cmp);
        if (i < hi) quickSort(a, i, hi, cmp);
    }

  
    public static Comparator<Producto> porCriterios(String... campos) {
        Comparator<Producto> c = null;
        for (String campo : campos) {
            Comparator<Producto> sig = unCampo(campo);
            c = (c == null) ? sig : c.thenComparing(sig);
        }
        return c == null ? Comparator.comparing(p -> p.nombre) : c;
    }

    private static Comparator<Producto> unCampo(String campo) {
        switch (campo) {
            case "precioASC":  return Comparator.comparingDouble(p -> p.precioUnitario);
            case "precioDescuento": return (a, b) -> Double.compare(b.precioUnitario, a.precioUnitario);
            case "stockASC":   return Comparator.comparingInt(p -> p.cantidad);
            case "stockDescuento":  return (a, b) -> Integer.compare(b.cantidad, a.cantidad);
            case "categoria":   return Comparator.comparing(p -> p.categoria);
            case "nombre":
            default:            return Comparator.comparing(p -> p.nombre, String.CASE_INSENSITIVE_ORDER);
        }
    }
}
