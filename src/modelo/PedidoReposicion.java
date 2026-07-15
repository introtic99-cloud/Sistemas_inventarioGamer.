package modelo;


public class PedidoReposicion {
    public int idPedido;
    public String productoNombre;
    public String proveedorCodigo;
    public int cantidadSolicitada;
    public int prioridad; // 1 = urgente, 5 = baja prioridad

    public PedidoReposicion(int idPedido, String productoNombre, String proveedorCodigo,
                             int cantidadSolicitada, int prioridad) {
        this.idPedido = idPedido;
        this.productoNombre = productoNombre;
        this.proveedorCodigo = proveedorCodigo;
        this.cantidadSolicitada = cantidadSolicitada;
        this.prioridad = prioridad;
    }

    @Override
    public String toString() {
        return "#" + idPedido + " | " + productoNombre + " x" + cantidadSolicitada
                + " | proveedor:" + proveedorCodigo + " | prioridad:" + prioridad;
    }
}
