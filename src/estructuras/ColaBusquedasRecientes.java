package estructuras;

import java.util.ArrayList;
import java.util.List;


public class ColaBusquedasRecientes {

    private static final int CAPACIDAD = 8;
    private final String[] datos = new String[CAPACIDAD];
    private int inicio = 0;   
    private int tamanio = 0;  

    public void agregar(String texto) {
        if (texto == null || texto.isEmpty()) return;
        int idx = indiceDe(texto);
        if (idx >= 0) eliminarEnPosicion(idx);

        if (tamanio < CAPACIDAD) {
            int pos = (inicio + tamanio) % CAPACIDAD;
            datos[pos] = texto;
            tamanio++;
        } else {
            datos[inicio] = texto;
            inicio = (inicio + 1) % CAPACIDAD;
        }
    }

    public List<String> obtenerTodas() {
        List<String> out = new ArrayList<>(tamanio);
        for (int i = tamanio - 1; i >= 0; i--) {
            out.add(datos[(inicio + i) % CAPACIDAD]);
        }
        return out;
    }

    public boolean contiene(String texto) { return indiceDe(texto) >= 0; }

    private int indiceDe(String texto) {
        for (int i = 0; i < tamanio; i++) {
            if (texto.equals(datos[(inicio + i) % CAPACIDAD])) return i;
        }
        return -1;
    }

    private void eliminarEnPosicion(int logico) {
        for (int i = logico; i < tamanio - 1; i++) {
            int a = (inicio + i) % CAPACIDAD;
            int b = (inicio + i + 1) % CAPACIDAD;
            datos[a] = datos[b];
        }
        int ultimo = (inicio + tamanio - 1) % CAPACIDAD;
        datos[ultimo] = null;
        tamanio--;
    }
}
