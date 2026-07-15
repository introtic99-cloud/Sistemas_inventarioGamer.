package inventario;

import java.util.ArrayDeque;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

import estructuras.ArbolAVL;
import estructuras.ArbolBinario;
import estructuras.ArbolBinarioBusqueda;
import estructuras.ArbolCategorias;
import estructuras.CatalogoProveedores;
import estructuras.ColaBusquedasRecientes;
import estructuras.ColaVentas;
import estructuras.ComparadorProductos;
import estructuras.Grafo;
import estructuras.ListaDoble;
import estructuras.ListaFavoritos;
import estructuras.ListaPedidosPendientes;
import estructuras.MatrizAlmacen;
import estructuras.PilaDeshacer;
import estructuras.RankingVentas;
import modelo.PedidoReposicion;
import modelo.Producto;
import modelo.Proveedor;
import modelo.Transaccion;
import modelo.VentaPendiente;

public class Inventario {

   public final ListaDoble lista = new ListaDoble();
    public final ArbolAVL avl = new ArbolAVL();
    public final ArbolBinarioBusqueda abb = new ArbolBinarioBusqueda();
    public final ArbolBinario<String> arbolBinarioDemo = new ArbolBinario<>();
    public final PilaDeshacer pilaDeshacer = new PilaDeshacer();
    public final ColaVentas colaVentas = new ColaVentas();
    public final PriorityQueue<Producto> heapAlertas =
            new PriorityQueue<>(Comparator.comparingInt(p -> p.cantidad));
    public final Grafo grafo = new Grafo();
    public final ColaBusquedasRecientes historial = new ColaBusquedasRecientes();
    public final ListaFavoritos favoritos = new ListaFavoritos();
    public final MatrizAlmacen almacen = new MatrizAlmacen();
    public final ArbolCategorias arbolCategorias = new ArbolCategorias();
    public final RankingVentas ranking = new RankingVentas();
    public final CatalogoProveedores proveedores = new CatalogoProveedores();
    public final ListaPedidosPendientes pedidos = new ListaPedidosPendientes();
 
    public int umbralAlerta = 5;
    private int correlativoPedido = 1;
 
    public String agregar(Producto p) {
        if (!lista.insertar(p)) return "Ya existe un producto llamado: " + p.nombre;
        avl.insertar(p);
        abb.insertar(p);
        grafo.agregarNodo(p.nombre);
        arbolCategorias.insertar(new String[]{p.categoria, p.plataforma, p.nombre});
        actualizarAlerta(p);
        String ubic = asignarUbicacionAutomatica(p);
        return "Producto agregado: " + p.nombre + ubic;
    }
 
    public String eliminar(String nombre) {
        Producto p = lista.eliminar(nombre);
        if (p == null) return "no hay en el sistema: " + nombre;
        avl.eliminar(nombre);
        abb.eliminar(nombre);
        grafo.eliminarNodo(nombre);
        heapAlertas.remove(p);
        MatrizAlmacen.Ubicacion u = almacen.ubicacionDe(nombre);
        if (u != null) almacen.liberar(u.fila, u.columna);
        pilaDeshacer.apilar(p);
        return "elminado: " + nombre + " (se puede deshacer)";
    }
 
    public String deshacerEliminacion() {
        if (pilaDeshacer.estaVacia()) return "Nada por deshacer.";
        Producto p = pilaDeshacer.desapilar();
        return agregar(p);
    }
 
    private String asignarUbicacionAutomatica(Producto p) {
        for (int fila = 0; fila < MatrizAlmacen.ESTANTES; fila++) {
            for (int col = 0; col < MatrizAlmacen.POSICIONES; col++) {
                if (almacen.asignar(fila, col, p)) {
                    return " (ubicado en estante " + fila + ", posicion " + col + ")";
                }
            }
        }
        return " (almacén sin espacio libre, sin ubicación física)";
    }
    public String reubicarProducto(String nombre, int fila, int col) {
        Producto p = lista.obtener(nombre);
        if (p == null) return "No existe: " + nombre;
        MatrizAlmacen.Ubicacion actual = almacen.ubicacionDe(nombre);
        if (almacen.ocupada(fila, col)) return "La celda estante " + fila + ", posicion " + col + " ya está ocupada.";
        if (actual != null) almacen.liberar(actual.fila, actual.columna);
        almacen.asignar(fila, col, p);
        return "Reubicado: " + nombre + " → estante " + fila + ", posicion " + col;
    }
    public MatrizAlmacen.Ubicacion ubicacionDe(String nombre) { return almacen.ubicacionDe(nombre); }
 
    public String editar(String nombre, int nuevaCantidad, double nuevoPrecio) {
        Producto p = lista.obtener(nombre);
        if (p == null) return "No existe: " + nombre;
        p.cantidad = nuevaCantidad;
        p.precioUnitario = nuevoPrecio;
        actualizarAlerta(p);
        return "Actualizado: " + nombre;
    }
 

    public String encolarVenta(String nombre, int cantidad, int prioridad) {
        Producto p = lista.obtener(nombre);
        if (p == null) return "No existe: " + nombre;
        if (cantidad <= 0) return "La cantidad debe ser mayor a 0.";

        int reservado = cantidadReservadaEnCola(p);
        int disponible = p.cantidad - reservado;
        if (cantidad > disponible) {
            return "Stock insuficiente. Disponible: " + disponible
                    + " (stock total " + p.cantidad + ", ya reservado en cola: " + reservado + ")";
        }

        int turno = colaVentas.siguienteTurno();
        int nivel = normalizarNivelPrioridad(prioridad);
        VentaPendiente venta = new VentaPendiente(turno, p, cantidad, nivel);
        colaVentas.encolar(venta);

        return String.format("Turno #%d encolado - %s | %d u | Prioridad: %s (posicion %d en su nivel). "
                + "El stock se descontara recien al atender el turno.",
                turno, p.nombre, cantidad, VentaPendiente.etiquetaPrioridad(nivel),
                colaVentas.tamanioPorNivel(nivel));
    }

   
    public String procesarSiguienteVenta() {
        VentaPendiente venta = colaVentas.desencolar();
        if (venta == null) return "Cola de ventas vacia - no hay turnos pendientes.";
        Producto p = venta.producto;

        int cantidadAVender = Math.min(venta.cantidad, p.cantidad);
        if (cantidadAVender <= 0) {
            actualizarAlerta(p);
            return "Turno #" + venta.turno + " no se pudo atender - sin stock de " + p.nombre + ".";
        }
        p.cantidad -= cantidadAVender;
        p.transacciones.add(new Transaccion("VENTA", cantidadAVender, p.precioUnitario));
        ranking.actualizar(p);
        actualizarAlerta(p);
        double total = cantidadAVender * p.precioUnitario;

        if (cantidadAVender < venta.cantidad) {
            return String.format("Turno #%d atendido PARCIALMENTE - %s | %d de %d u | Total S/%.2f | Prioridad: %s",
                    venta.turno, p.nombre, cantidadAVender, venta.cantidad, total, venta.etiquetaPrioridad());
        }
        return String.format("Turno #%d atendido - %s | %d u | Total S/%.2f | Prioridad: %s",
                venta.turno, p.nombre, cantidadAVender, total, venta.etiquetaPrioridad());
    }

    public VentaPendiente verProximaVenta() { return colaVentas.primero(); }

    public List<VentaPendiente> listarColaVentas() { return colaVentas.listarEnOrdenDeAtencion(); }

    private int cantidadReservadaEnCola(Producto p) {
        int total = 0;
        for (VentaPendiente v : colaVentas.listarEnOrdenDeAtencion()) {
            if (v.producto == p) total += v.cantidad;
        }
        return total;
    }

    private int normalizarNivelPrioridad(int prioridad) {
        if (prioridad < 1) return 1;
        if (prioridad > ColaVentas.NIVELES) return ColaVentas.NIVELES;
        return prioridad;
    }
 
    private void actualizarAlerta(Producto p) {
        heapAlertas.remove(p);
        if (p.cantidad <= umbralAlerta) heapAlertas.add(p);
    }
 
    public void eliminarAlerta(Producto p) { actualizarAlerta(p); }
 
    public List<Producto> alertasStockBajo() {
        PriorityQueue<Producto> copia = new PriorityQueue<>(heapAlertas);
        List<Producto> out = new java.util.ArrayList<>(copia.size());
        while (!copia.isEmpty()) out.add(copia.poll());
        return out;
    }
    public Producto verAlertaMasUrgente() { return heapAlertas.peek(); }
 
    public String atenderAlertaMasUrgente() {
        Producto p = heapAlertas.poll();
        if (p == null) return "No hay alertas de stock pendientes.";
 
        String proveedorCodigo = null;
        for (Proveedor pr : proveedores.listar()) {
            if (pr.categoria.equalsIgnoreCase(p.categoria)) { proveedorCodigo = pr.codigo; break; }
        }
        if (proveedorCodigo == null) {
            return "Alerta atendida: " + p.nombre + " (sin proveedor registrado para reponer automáticamente).";
        }
        int cantidadAReponer = Math.max(umbralAlerta * 2, 10);
        String msg = generarPedido(p.nombre, proveedorCodigo, cantidadAReponer, 1);
        return "Alerta atendida: " + p.nombre + " (stock=" + p.cantidad + "). " + msg;
    }
 
    public List<Producto> listar() { return lista.aLista(); }
 
    public double valorInventario() {
        double tot = 0;
        for (Producto p : lista) tot += p.valorTotal();
        return tot;
    }
 
    public Producto buscar(String nombre) {
        historial.agregar(nombre);
        return avl.buscar(nombre);
    }
 
    public List<Producto> buscarPorPrefijo(String prefijo) {
        historial.agregar(prefijo);
        return avl.porPrefijo(prefijo);
    }
 
    public String agregarProveedor(Proveedor p) {
        if (proveedores.estaLleno()) return "Catálogo de proveedores lleno (máx. " + CatalogoProveedores.CAPACIDAD + ").";
        if (!proveedores.insertar(p)) return "Ya existe un proveedor con código: " + p.codigo;
        return "Proveedor registrado: " + p.nombre;
    }
 
    public Proveedor leerProveedor(String codigo) { return proveedores.leer(codigo); }
 
    public String actualizarProveedor(String codigo, String telefono, double calificacion) {
        if (!proveedores.actualizar(codigo, telefono, calificacion)) return "No existe proveedor con código: " + codigo;
        return "Proveedor actualizado: " + codigo;
    }
 
    public String eliminarProveedor(String codigo) {
        if (!proveedores.eliminar(codigo)) return "No existe proveedor con código: " + codigo;
        return "Proveedor eliminado: " + codigo;
    }
 
    public List<Proveedor> listarProveedores() { return proveedores.listar(); }
    
    public String generarPedido(String productoNombre, String proveedorCodigo, int cantidad, int prioridad) {
        if (lista.obtener(productoNombre) == null) return "No existe el producto: " + productoNombre;
        if (proveedores.leer(proveedorCodigo) == null) return "No existe el proveedor: " + proveedorCodigo;
        PedidoReposicion ped = new PedidoReposicion(correlativoPedido++, productoNombre, proveedorCodigo, cantidad, prioridad);
        pedidos.insertarAlFinal(ped);
        return "Pedido #" + ped.idPedido + " generado para " + productoNombre;
    }
 
    public PedidoReposicion buscarPedido(int idPedido) { return pedidos.buscar(idPedido); }
 
    public String recibirPedido(int idPedido) {
        PedidoReposicion ped = pedidos.buscar(idPedido);
        if (ped == null) return "No existe el pedido #" + idPedido;
        Producto p = lista.obtener(ped.productoNombre);
        if (p != null) {
            p.cantidad += ped.cantidadSolicitada;
            p.transacciones.add(new Transaccion("REPOSICION", ped.cantidadSolicitada, p.precioUnitario));
            actualizarAlerta(p);
        }
        pedidos.eliminar(idPedido);
        return "Pedido #" + idPedido + " recibido. Stock de " + ped.productoNombre + " actualizado.";
    }
 
    public void ordenarPedidosPorPrioridad() { pedidos.ordenarPorPrioridad(); }
 
    public List<PedidoReposicion> listarPedidos() { return pedidos.aLista(); }
 
 
    
    public void reconstruirArbolBinarioDemo() {
        List<Producto> productos = lista.aLista();
        java.util.Set<String> categoriasHardware = new java.util.LinkedHashSet<>();
        java.util.Set<String> categoriasConsola = new java.util.LinkedHashSet<>();
        java.util.Set<String> categoriasHW = java.util.Set.of(
                "Periféricos", "Componentes", "Almacenamiento", "Audio", "Monitores", "Redes");
        for (Producto p : productos) {
            if (categoriasHW.contains(p.categoria)) categoriasHardware.add(p.categoria);
            else categoriasConsola.add(p.categoria);
        }
 
        ArbolBinario.Nodo<String> raiz = arbolBinarioDemo.establecerRaiz("Inventario Gamer");
        ArbolBinario.Nodo<String> ramaHW = arbolBinarioDemo.insertarIzquierdo(raiz, "Hardware y Periféricos");
        ArbolBinario.Nodo<String> ramaConsola = arbolBinarioDemo.insertarDerecho(raiz, "Consolas y Software");
 
        ArbolBinario.Nodo<String> cursor = ramaHW;
        boolean izq = true;
        for (String cat : categoriasHardware) {
            cursor = izq ? arbolBinarioDemo.insertarIzquierdo(cursor, cat)
                         : arbolBinarioDemo.insertarDerecho(cursor, cat);
            izq = !izq;
        }
        cursor = ramaConsola;
        izq = true;
        for (String cat : categoriasConsola) {
            cursor = izq ? arbolBinarioDemo.insertarIzquierdo(cursor, cat)
                         : arbolBinarioDemo.insertarDerecho(cursor, cat);
            izq = !izq;
        }
    }
 
    public void reconstruirABB() {
        abb.limpiar();
        for (Producto p : lista.aLista()) abb.insertar(p);
    }
}