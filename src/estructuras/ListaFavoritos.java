package estructuras;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

public class ListaFavoritos {

    private final LinkedHashSet<String> datos = new LinkedHashSet<>();

    public boolean agregar(String nombre) { return datos.add(nombre); }
    public boolean eliminar(String nombre) { return datos.remove(nombre); }
    public List<String> obtener() { return new ArrayList<>(datos); }

    public boolean mover(String nombre, boolean arriba) {
        List<String> lista = new ArrayList<>(datos);
        int i = lista.indexOf(nombre);
        if (i < 0) return false;
        int j = arriba ? i - 1 : i + 1;
        if (j < 0 || j >= lista.size()) return false;
        String tmp = lista.get(i);
        lista.set(i, lista.get(j));
        lista.set(j, tmp);
        datos.clear();
        datos.addAll(lista);
        return true;
    }

    public void exportarCSV(String archivo) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(archivo))) {
            bw.write("nombre\n");
            for (String s : datos) { bw.write(s); bw.write("\n"); }
        }
    }
}
