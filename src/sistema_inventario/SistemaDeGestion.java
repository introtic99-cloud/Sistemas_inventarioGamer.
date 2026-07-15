package sistema_inventario;



import algoritmos.Busqueda;
import algoritmos.Ordenamiento;
import estructuras.ArbolAVL;
import estructuras.ArbolBinario;
import estructuras.ArbolBinarioBusqueda;
import estructuras.ComparadorProductos;
import estructuras.MatrizAlmacen;
import inventario.Inventario;
import modelo.PedidoReposicion;
import modelo.Producto;
import modelo.Proveedor;
import modelo.Transaccion;
import modelo.VentaPendiente;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import javax.swing.tree.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

public class SistemaDeGestion extends javax.swing.JFrame {

    

    private static final Color C_BG        = new Color(245, 247, 250);
    private static final Color C_HEADER    = new Color(15, 52, 96);
    private static final Color C_ACCENT    = new Color(0, 120, 215);
    private static final Color C_GREEN     = new Color(39, 174, 96);
    private static final Color C_RED       = new Color(192, 57, 43);
    private static final Color C_ORANGE    = new Color(230, 126, 34);
    private static final Color C_PURPLE    = new Color(142, 68, 173);
    private static final Color C_TABLE_HDR = new Color(30, 60, 100);
    private static final Color C_ROW_ALT   = new Color(235, 242, 252);
    private static final Font  F_TITLE     = new Font("Segoe UI", Font.BOLD, 22);
    private static final Font  F_LABEL     = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font  F_BOLD      = new Font("Segoe UI", Font.BOLD, 13);
    private static final Font  F_SMALL     = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Font  F_CONSOLE   = new Font("Consolas",  Font.PLAIN, 12);
    private static final Font  F_TAB       = new Font("Segoe UI", Font.BOLD,  12);

    private static final String[] CATEGORIAS = {
        "Periféricos", "Componentes", "Almacenamiento", "Audio",
        "Monitores", "Redes", "Software", "Consolas", "Accesorios", "Otros"
    };
    private static final String[] PLATAFORMAS = {
        "PC", "PS5", "Xbox Series", "Nintendo Switch", "Universal", "Otro"
    };

    private final Inventario inventario = new Inventario();

    private JComboBox<String> cbCategoria, cbPlataforma;
    private JTextField tfNombre, tfCantidad, tfPrecio;
    private JComboBox<String> cbElimNombre;
    private JComboBox<String> cbActNombre; private JTextField tfActCantidad, tfActPrecio;
    private JComboBox<String> cbActCategoria, cbActPlataforma;
    private JComboBox<String> cbBusNombre, cbBusCategoria; private JTextField tfRangoMin, tfRangoMax;
    private JComboBox<String> cbVentaNombre; private JTextField tfVentaCantidad;
    private JComboBox<String> cbVentaPrioridad; private JTable tablaColaVentas; private JLabel lblColaVentasInfo;
    private JComboBox<String> cbCmp1, cbCmp2, cbCmp3;
    private JTextField tfFavNombre;
    private JComboBox<String> cbProvCodigo; private JTextField tfProvNombre, tfProvTelefono, tfProvCalificacion;
    private JComboBox<String> cbProvCategoria;
    private JComboBox<String> cbPedProducto, cbPedProveedor, cbPedId; private JTextField tfPedCantidad;
    private JComboBox<String> cbPedPrioridad;
    private JTable tablaInventario, tablaCmp, tablaRanking, tablaProveedores, tablaPedidos, tablaAlertas;
    private JComboBox<String> comboCategoriaRanking;
    private JTree arbolCat;
    private JComboBox<String> comboCriterio;
    private DefaultListModel<String> modeloFav, modeloHistorial;
    private JTextArea logArea;
    private JLabel lblTotal, lblProductos, lblAlertas;

    private PanelDibujoArbol panelDibujoBinario, panelDibujoABB, panelDibujoAVL;
    private JTextArea taRecorridosBinario, taRecorridosABB, taRecorridosAVL, taBitacoraAVL;
    private JTextField tfABBNombre, tfABBEliminar, tfAVLNombre, tfAVLEliminar;
    private JLabel lblAlturaABB, lblAlturaAVL, lblComparacionAlturas;

    private JButton[][] celdasBtn;
    private int matrizSelFila = -1, matrizSelCol = -1;
    private JLabel lblMatrizInfo, lblMatrizOcupacion;
    private JComboBox<String> cbMatrizProducto;

    public SistemaDeGestion() {
        initComponents();
        cargarDatosMuestra();
        setTitle("Sistema de Gestión de Inventario");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 700));
        pack();
        setLocationRelativeTo(null);
    }

    private void cargarDatosMuestra() {
        Object[][] datos = {
            {"Teclado Mecánico HyperX",  "Periféricos",    "PC",             45,  189.90},
            {"Mouse Logitech G502",       "Periféricos",    "PC",             38,  149.90},
            {"Monitor LG 27\"144Hz",    "Monitores",      "Universal",      12,  899.00},
            {"SSD Samsung 1TB",          "Almacenamiento", "PC",             60,  299.00},
            {"Auriculares Sony WH-1000", "Audio",          "Universal",      20,  459.00},
            {"GPU RTX 4060",             "Componentes",    "PC",              8, 1899.00},
            {"RAM Corsair 32GB DDR5",    "Componentes",    "PC",             25,  349.00},
            {"Control DualSense PS5",    "Accesorios",     "PS5",            50,  249.00},
            {"Nintendo Switch OLED",     "Consolas",       "Nintendo Switch", 45, 1299.00},
            {"Router TP-Link AX3000",    "Redes",          "Universal",      18,  229.00},
            {"Webcam Logitech C920",     "Periféricos",    "PC",             22,  229.90},
            {"Disco Duro WD 2TB",        "Almacenamiento", "Universal",      40,  189.00},
            {"Pad Mouse XL Corsair",     "Accesorios",     "PC",             55,   69.90},
            {"Windows 11 Pro",           "Software",       "PC",             15,  459.00},
            {"Hub USB-C 7 en 1",         "Accesorios",     "Universal",      33,   89.90},
        };
        for (Object[] d : datos) {
            Producto p = new Producto((String)d[0], (String)d[1], (String)d[2], (int)d[3], (double)d[4]);
            inventario.agregar(p);
        }
        registrarVentaMuestra("Mouse Logitech G502", 12);
        registrarVentaMuestra("Teclado Mecánico HyperX", 8);
        registrarVentaMuestra("SSD Samsung 1TB", 15);
        registrarVentaMuestra("Pad Mouse XL Corsair", 20);
        registrarVentaMuestra("Hub USB-C 7 en 1", 10);
        registrarVentaMuestra("Control DualSense PS5", 7);
        registrarVentaMuestra("Mouse Logitech G502", 20);       
        registrarVentaMuestra("Teclado Mecánico HyperX", 25); 
        registrarVentaMuestra("SSD Samsung 1TB", 20);            
        registrarVentaMuestra("Pad Mouse XL Corsair", 15);       
        registrarVentaMuestra("Control DualSense PS5", 25);     
        registrarVentaMuestra("Nintendo Switch OLED", 35);      

        inventario.favoritos.agregar("Mouse Logitech G502");
        inventario.favoritos.agregar("GPU RTX 4060");
        inventario.favoritos.agregar("Monitor LG 27\"144Hz");
        modeloFav.addElement("Mouse Logitech G502");
        modeloFav.addElement("GPU RTX 4060");
        modeloFav.addElement("Monitor LG 27\"144Hz");

        inventario.agregarProveedor(new Proveedor("PRV001", "TechSupply Perú SAC", "Periféricos", "01-4567890", 4.5));
        inventario.agregarProveedor(new Proveedor("PRV002", "GamerParts Import", "Componentes", "01-2223344", 4.8));
        inventario.agregarProveedor(new Proveedor("PRV003", "Consolas del Sur EIRL", "Consolas", "01-9988776", 4.2));

        inventario.generarPedido("GPU RTX 4060", "PRV002", 10, 1);
        inventario.generarPedido("Nintendo Switch OLED", "PRV003", 5, 2);
        inventario.generarPedido("Mouse Logitech G502", "PRV001", 25, 3);

        refrescarTabla();
        actualizarRanking();
        actualizarArbolCategorias();
        actualizarEstadisticas();
        refrescarTablaProveedores();
        refrescarTablaPedidos();
        inventario.reconstruirArbolBinarioDemo();
        actualizarVistaArbolBinario();
        actualizarVistaABB();
        actualizarVistaAVL();
    }

    private void registrarVentaMuestra(String nom, int cant) {
        Producto p = inventario.buscar(nom);
        if (p == null) return;
        p.cantidad -= cant;
        p.transacciones.add(new Transaccion("VENTA", cant, p.precioUnitario));
        inventario.ranking.actualizar(p);
    }

    private void initComponents() {
        getContentPane().setBackground(C_BG);
        setLayout(new BorderLayout(0, 0));

        add(buildHeader(),   BorderLayout.NORTH);
        add(buildCenter(),   BorderLayout.CENTER);
        add(buildConsola(),  BorderLayout.SOUTH);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(C_HEADER);
        header.setBorder(new EmptyBorder(16, 24, 16, 24));

        JLabel titulo = new JLabel("Sistema de Gestión de Inventario");
        titulo.setFont(F_TITLE);
        titulo.setForeground(Color.WHITE);
        titulo.setIcon(null);
        header.add(titulo, BorderLayout.WEST);

        JPanel stats = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 0));
        stats.setOpaque(false);
        lblProductos = makeBadge("0 productos", C_ACCENT);
        lblTotal     = makeBadge("S/ 0.00 total", C_GREEN);
        lblAlertas   = makeBadge("0 alertas", C_ORANGE);
        stats.add(lblProductos); stats.add(lblTotal); stats.add(lblAlertas);
        header.add(stats, BorderLayout.EAST);
        return header;
    }

    private JLabel makeBadge(String txt, Color bg) {
        JLabel l = new JLabel(txt);
        l.setFont(new Font("Segoe UI", Font.BOLD, 12));
        l.setForeground(Color.WHITE);
        l.setOpaque(true);
        l.setBackground(bg);
        l.setBorder(new EmptyBorder(5, 12, 5, 12));
        return l;
    }

    private JSplitPane buildCenter() {
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, buildNavegacionLateral(), buildRightPanel());
        split.setDividerLocation(560);
        split.setResizeWeight(0.40);
        split.setBorder(null);
        split.setDividerSize(6);
        split.setBackground(C_BG);
        return split;
    }

    private JPanel buildRightPanel() {
        JPanel p = new JPanel(new BorderLayout(0, 0));
        p.setBackground(C_BG);
        p.setBorder(new EmptyBorder(12, 6, 6, 12));

        tablaInventario = new JTable(new DefaultTableModel(
            new String[]{"Nombre","Categoría","Plataforma","Cant.","Precio","Valor Total"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        }) {
            public Component prepareRenderer(TableCellRenderer r, int row, int col) {
                Component c = super.prepareRenderer(r, row, col);
                if (!isRowSelected(row)) c.setBackground(row % 2 == 0 ? Color.WHITE : C_ROW_ALT);
                return c;
            }
        };
        tablaInventario.setFont(F_LABEL);
        tablaInventario.setRowHeight(28);
        tablaInventario.setShowGrid(false);
        tablaInventario.setIntercellSpacing(new Dimension(0,0));
        tablaInventario.getTableHeader().setFont(F_BOLD);
        estilizarHeader(tablaInventario, C_TABLE_HDR, Color.WHITE);
        tablaInventario.getTableHeader().setPreferredSize(new Dimension(0, 34));
        tablaInventario.setSelectionBackground(new Color(0, 120, 215, 80));

        int[] widths = {200, 110, 110, 60, 80, 90};
        for (int i=0;i<widths.length;i++) tablaInventario.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);

        JScrollPane scroll = new JScrollPane(tablaInventario);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(200,210,230)));
        scroll.getViewport().setBackground(Color.WHITE);

        JLabel lbl = new JLabel("Inventario");
        lbl.setFont(F_BOLD);
        lbl.setForeground(C_HEADER);
        lbl.setBorder(new EmptyBorder(0,0,6,0));

        p.add(lbl, BorderLayout.NORTH);
        p.add(scroll, BorderLayout.CENTER);
        return p;
    }

    private static final Color C_SIDEBAR       = new Color(15, 52, 96);
    private static final Color C_SIDEBAR_HOVER = new Color(255, 255, 255, 18);
    private static final Color C_SIDEBAR_ACTIVE= new Color(255, 255, 255, 22);
    private static final Color C_SIDEBAR_TEXT  = new Color(255, 255, 255, 217);
    private static final Color C_SIDEBAR_GROUP = new Color(255, 255, 255, 110);
    private static final Color C_ACTIVE_BORDE  = C_GREEN;

    private CardLayout cardLayout;
    private JPanel panelContenido;
    private final java.util.List<ItemNav> itemsNav = new ArrayList<>();

    private static class ItemNav {
        final JPanel fila;
        final IconoSidebar icono;
        final JLabel texto;
        final String idCard;
        ItemNav(JPanel fila, IconoSidebar icono, JLabel texto, String idCard) {
            this.fila = fila; this.icono = icono; this.texto = texto; this.idCard = idCard;
        }
    }

    private static class IconoSidebar extends JComponent {
        private final String tipo;
        private Color color;
        IconoSidebar(String tipo, Color color) {
            this.tipo = tipo; this.color = color;
            setPreferredSize(new Dimension(18, 18));
            setMinimumSize(new Dimension(18, 18));
            setMaximumSize(new Dimension(18, 18));
            setOpaque(false);
        }
        void setColor(Color c) { this.color = c; repaint(); }

        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(color);
            g.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int w = getWidth(), h = getHeight();
            int cx = w/2, cy = h/2;
            switch (tipo) {
                case "agregar": 
                    g.drawLine(cx, cy-6, cx, cy+6);
                    g.drawLine(cx-6, cy, cx+6, cy);
                    break;
                case "actualizar": 
                    g.drawLine(cx-6, cy+6, cx-2, cy+2);
                    g.drawLine(cx-2, cy+2, cx+6, cy-6);
                    g.drawLine(cx+6, cy-6, cx+8, cy-4);
                    g.drawLine(cx+8, cy-4, cx, cy+4);
                    g.fillOval(cx-7, cy+5, 3, 3);
                    break;
                case "eliminar": 
                    g.drawRect(cx-5, cy-3, 10, 9);
                    g.drawLine(cx-7, cy-3, cx+7, cy-3);
                    g.drawLine(cx-2, cy-3, cx-2, cy-6);
                    g.drawLine(cx+2, cy-3, cx+2, cy-6);
                    g.drawLine(cx-2, cy-6, cx+2, cy-6);
                    break;
                case "buscar":
                    g.drawOval(cx-6, cy-6, 9, 9);
                    g.drawLine(cx+2, cy+2, cx+7, cy+7);
                    break;
                case "ranking": 
                    g.drawLine(cx-6, cy+6, cx-6, cy+1);
                    g.drawLine(cx-1, cy+6, cx-1, cy-4);
                    g.drawLine(cx+4, cy+6, cx+4, cy-7);
                    break;
                case "comparar": 
                    g.drawLine(cx, cy-7, cx, cy+6);
                    g.drawLine(cx-7, cy-3, cx+7, cy-3);
                    g.drawOval(cx-9, cy-3, 5, 5);
                    g.drawOval(cx+4, cy-3, 5, 5);
                    break;
                case "ordenar": 
                    g.drawLine(cx-5, cy-2, cx-5, cy+6);
                    g.drawLine(cx-7, cy, cx-5, cy-3);
                    g.drawLine(cx-3, cy, cx-5, cy-3);
                    g.drawLine(cx, cy-6, cx+7, cy-6);
                    g.drawLine(cx, cy, cx+5, cy);
                    g.drawLine(cx, cy+6, cx+3, cy+6);
                    break;
                case "ventas": 
                    g.drawOval(cx-6, cy-6, 12, 12);
                    g.drawLine(cx, cy-3, cx, cy+3);
                    g.drawLine(cx-2, cy-2, cx+2, cy-2);
                    break;
                case "favoritos":
                    int[] xs = new int[10], ys = new int[10];
                    for (int i=0;i<10;i++) {
                        double ang = Math.PI/2 + i*Math.PI/5;
                        double r = (i%2==0) ? 7 : 3.2;
                        xs[i] = cx + (int)Math.round(r*Math.cos(ang));
                        ys[i] = cy - (int)Math.round(r*Math.sin(ang));
                    }
                    g.drawPolygon(xs, ys, 10);
                    break;
                case "historial": 
                    g.drawOval(cx-7, cy-7, 14, 14);
                    g.drawLine(cx, cy, cx, cy-4);
                    g.drawLine(cx, cy, cx+3, cy+1);
                    break;
                case "categorias":
                    g.drawRect(cx-7, cy-2, 14, 8);
                    g.drawLine(cx-7, cy-2, cx-4, cy-2);
                    g.drawLine(cx-4, cy-2, cx-2, cy-5);
                    g.drawLine(cx-2, cy-5, cx+3, cy-5);
                    g.drawLine(cx+3, cy-5, cx+5, cy-2);
                    break;
                case "proveedores": 
                    g.drawRect(cx-7, cy-2, 8, 6);
                    g.drawRect(cx+1, cy, 5, 4);
                    g.drawOval(cx-5, cy+4, 3, 3);
                    g.drawOval(cx+3, cy+4, 3, 3);
                    break;
                case "pedidos": 
                    g.drawRect(cx-6, cy-7, 12, 14);
                    g.drawLine(cx-4, cy-3, cx+4, cy-3);
                    g.drawLine(cx-4, cy, cx+4, cy);
                    g.drawLine(cx-4, cy+3, cx+4, cy+3);
                    break;
                case "alertas": 
                    g.drawLine(cx, cy-7, cx-7, cy+6);
                    g.drawLine(cx, cy-7, cx+7, cy+6);
                    g.drawLine(cx-7, cy+6, cx+7, cy+6);
                    g.drawLine(cx, cy-1, cx, cy+2);
                    g.fillOval(cx-1, cy+3, 2, 2);
                    break;
                case "arboles": 
                    g.fillOval(cx-2, cy-7, 4, 4);
                    g.drawLine(cx, cy-3, cx-4, cy+1);
                    g.drawLine(cx, cy-3, cx+4, cy+1);
                    g.fillOval(cx-6, cy+1, 4, 4);
                    g.fillOval(cx+2, cy+1, 4, 4);
                    break;
                case "matriz": 
                    g.drawRect(cx-7, cy-7, 14, 14);
                    g.drawLine(cx-7, cy-2, cx+7, cy-2);
                    g.drawLine(cx-7, cy+3, cx+7, cy+3);
                    g.drawLine(cx-2, cy-7, cx-2, cy+7);
                    g.drawLine(cx+3, cy-7, cx+3, cy+7);
                    break;
                case "tads": 
                    g.drawRect(cx-6, cy-7, 12, 14);
                    g.drawLine(cx-4, cy-4, cx+4, cy-4);
                    g.drawLine(cx-4, cy-1, cx+4, cy-1);
                    g.drawLine(cx-4, cy+2, cx+4, cy+2);
                    g.drawLine(cx-4, cy+5, cx+1, cy+5);
                    break;
                default:
                    g.drawOval(cx-6, cy-6, 12, 12);
            }
            g.dispose();
        }
    }

    private JPanel buildNavegacionLateral() {
        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBackground(C_BG);

        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(C_SIDEBAR);
        sidebar.setBorder(new EmptyBorder(18, 0, 18, 0));
        sidebar.setPreferredSize(new Dimension(230, 0));

        JPanel marca = new JPanel(); marca.setLayout(new BoxLayout(marca, BoxLayout.Y_AXIS));
        marca.setOpaque(false); marca.setBorder(new EmptyBorder(0, 20, 16, 20));
        marca.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel tMarca = new JLabel("Sistema de Gestión");
        tMarca.setFont(new Font("Segoe UI", Font.BOLD, 14)); tMarca.setForeground(Color.WHITE);
        JLabel sMarca = new JLabel("Inventario");
        sMarca.setFont(new Font("Segoe UI", Font.PLAIN, 11)); sMarca.setForeground(new Color(255,255,255,140));
        marca.add(tMarca); marca.add(Box.createVerticalStrut(2)); marca.add(sMarca);
        JSeparator sep0 = new JSeparator(); sep0.setForeground(new Color(255,255,255,30));
        JPanel marcaWrap = new JPanel(new BorderLayout()); marcaWrap.setOpaque(false);
        marcaWrap.add(marca, BorderLayout.NORTH); marcaWrap.add(sep0, BorderLayout.SOUTH);
        marcaWrap.setAlignmentX(Component.LEFT_ALIGNMENT);
        marcaWrap.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        sidebar.add(marcaWrap);
        sidebar.add(Box.createVerticalStrut(6));

        cardLayout = new CardLayout();
        panelContenido = new JPanel(cardLayout);
        panelContenido.setBackground(C_BG);
        panelContenido.setBorder(new EmptyBorder(8, 8, 0, 0));

        agregarGrupo(sidebar, "INVENTARIO");
        agregarItem(sidebar, "agregar", "Agregar producto", "agregar", buildPanelAgregar());
        agregarItem(sidebar, "buscar", "Buscar producto", "buscar", buildPanelBuscar());
        agregarItem(sidebar, "actualizar", "Actualizar producto", "actualizar", buildPanelActualizar());
        agregarItem(sidebar, "eliminar", "Eliminar producto", "eliminar", buildPanelEliminar());

        agregarGrupo(sidebar, "VENTAS Y PEDIDOS");
        agregarItem(sidebar, "ventas", "Ventas", "ventas", buildPanelVentas());
        agregarItem(sidebar, "pedidos", "Pedidos", "pedidos", buildPanelPedidos());
        agregarItem(sidebar, "alertas", "Alertas", "alertas", buildPanelAlertas());
        agregarItem(sidebar, "proveedores", "Proveedores", "proveedores", buildPanelProveedores());
        
        agregarGrupo(sidebar, "ORGANIZACIÓN");
        agregarItem(sidebar, "categorias", "Categorías", "categorias", buildPanelCategorias());
        agregarItem(sidebar, "favoritos", "Favoritos", "favoritos", buildPanelFavoritos());
        agregarItem(sidebar, "historial", "Historial", "historial", buildPanelHistorial());
        agregarItem(sidebar, "matriz", "Almacén (Matriz)", "matriz", buildPanelMatriz());

        agregarGrupo(sidebar, "ANÁLISIS");
        agregarItem(sidebar, "ranking", "Ranking", "ranking", buildPanelRanking());
        agregarItem(sidebar, "comparar", "Comparar", "comparar", buildPanelComparar());
        agregarItem(sidebar, "ordenar", "Ordenar", "ordenar", buildPanelOrdenar());

        agregarGrupo(sidebar, "ESTRUCTURAS DE DATOS");
        agregarItem(sidebar, "arboles", "Árboles", "arboles", buildPanelArboles());
       



        sidebar.add(Box.createVerticalGlue());

        JScrollPane scrollSidebar = new JScrollPane(sidebar);
        scrollSidebar.setBorder(null);
        scrollSidebar.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollSidebar.getViewport().setBackground(C_SIDEBAR);
        scrollSidebar.getVerticalScrollBar().setUnitIncrement(16);

        raiz.add(scrollSidebar, BorderLayout.WEST);
        raiz.add(panelContenido, BorderLayout.CENTER);

        if (!itemsNav.isEmpty()) seleccionarItem(itemsNav.get(0));
        return raiz;
    }

    private void agregarGrupo(JPanel sidebar, String titulo) {
        JLabel lbl = new JLabel(titulo);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lbl.setForeground(C_SIDEBAR_GROUP);
        lbl.setBorder(new EmptyBorder(16, 20, 6, 20));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        lbl.setMaximumSize(new Dimension(Integer.MAX_VALUE, lbl.getPreferredSize().height + 22));
        sidebar.add(lbl);
    }

    private void agregarItem(JPanel sidebar, String tipoIcono, String texto, String idCard, Component panelAsociado) {
        panelContenido.add(panelAsociado, idCard);

        final int ALTURA_FILA = 44;
        final int SEPARACION = 14;

        JPanel fila = new JPanel(new GridBagLayout());
        fila.setOpaque(true);
        fila.setBackground(C_SIDEBAR);
        fila.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 3, 0, 0, C_SIDEBAR),
                new EmptyBorder(0, 17, 0, 16)));
        fila.setAlignmentX(Component.LEFT_ALIGNMENT);
        fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, ALTURA_FILA));
        fila.setPreferredSize(new Dimension(210, ALTURA_FILA));
        fila.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        IconoSidebar icono = new IconoSidebar(tipoIcono, C_SIDEBAR_TEXT);
        icono.setPreferredSize(new Dimension(0, 0));
        icono.setMinimumSize(new Dimension(0, 0));
        icono.setMaximumSize(new Dimension(0, 0));

        JLabel lblTexto = new JLabel(texto, SwingConstants.LEFT);
        lblTexto.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblTexto.setForeground(C_SIDEBAR_TEXT);

        GridBagConstraints gTexto = new GridBagConstraints();
        gTexto.gridx = 0; gTexto.gridy = 0; gTexto.anchor = GridBagConstraints.WEST;
        gTexto.weightx = 1.0; gTexto.fill = GridBagConstraints.HORIZONTAL;
        fila.add(lblTexto, gTexto);

        ItemNav item = new ItemNav(fila, icono, lblTexto, idCard);
        itemsNav.add(item);

        fila.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { seleccionarItem(item); }
            public void mouseEntered(MouseEvent e) {
                if (!idCard.equals(idCardActivo)) {
                    fila.setBackground(C_SIDEBAR_HOVER);
                    sidebar.repaint();
                }
            }
            public void mouseExited(MouseEvent e) {
                if (!idCard.equals(idCardActivo)) {
                    fila.setBackground(C_SIDEBAR);
                    sidebar.repaint();
                }
            }
        });
     
        MouseAdapter delegadoClic = new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { seleccionarItem(item); }
        };
        icono.addMouseListener(delegadoClic);
        lblTexto.addMouseListener(delegadoClic);

        sidebar.add(fila);
    }

    private String idCardActivo = null;

    private void seleccionarItem(ItemNav item) {
        idCardActivo = item.idCard;
        for (ItemNav it : itemsNav) {
            boolean activo = it == item;
            it.fila.setBackground(activo ? C_SIDEBAR_ACTIVE : C_SIDEBAR);
            it.fila.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 3, 0, 0, activo ? C_ACTIVE_BORDE : C_SIDEBAR),
                    new EmptyBorder(0, 17, 0, 16)));
            it.texto.setForeground(activo ? Color.WHITE : C_SIDEBAR_TEXT);
            it.icono.setColor(activo ? Color.WHITE : C_SIDEBAR_TEXT);
        }
        cardLayout.show(panelContenido, item.idCard);
        if (!itemsNav.isEmpty()) {
            Container raizSidebar = itemsNav.get(0).fila.getParent();
            if (raizSidebar != null) { raizSidebar.revalidate(); raizSidebar.repaint(); }
        }
    }
    private JPanel buildConsola() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(new Color(20, 30, 48));
        p.setBorder(new EmptyBorder(0, 0, 0, 0));

        JLabel hdr = new JLabel("Consola del Sistema");
        hdr.setFont(F_BOLD); hdr.setForeground(new Color(100, 200, 255));
        hdr.setBorder(new EmptyBorder(6, 8, 4, 8));
        p.add(hdr, BorderLayout.NORTH);

        logArea = new JTextArea(5, 0);
        logArea.setEditable(false);
        logArea.setFont(F_CONSOLE);
        logArea.setBackground(new Color(13, 20, 35));
        logArea.setForeground(new Color(180, 255, 180));
        logArea.setCaretColor(Color.WHITE);
        logArea.setBorder(new EmptyBorder(4, 12, 8, 8));
        JScrollPane sc = new JScrollPane(logArea);
        sc.setBorder(null);
        p.add(sc, BorderLayout.CENTER);
        p.setPreferredSize(new Dimension(0, 130));
        return p;
    }

    private JPanel cardPanel(String titulo, Color color) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
            new EmptyBorder(10,10,10,10),
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color, 2, true),
                new EmptyBorder(14, 14, 14, 14))
        ));
        return p;
    }

    private static final Color C_BTN_NEUTRO = new Color(90, 90, 90);

    private JButton primaryBtn(String txt, Color bg) {
        JButton b = new JButton(txt);
        Color neutro = C_BTN_NEUTRO;
        b.setFont(F_BOLD); b.setBackground(neutro); b.setForeground(Color.WHITE);
        b.setBorderPainted(false); b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(10, 18, 10, 18));
        b.addMouseListener(new MouseAdapter() {
            Color orig = neutro;
            public void mouseEntered(MouseEvent e) { b.setBackground(orig.darker()); }
            public void mouseExited(MouseEvent e)  { b.setBackground(orig); }
        });
        return b;
    }

    private JTextField styledField(int cols) {
        JTextField tf = new JTextField(cols);
        tf.setFont(F_LABEL);
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(180,190,210)),
            new EmptyBorder(6, 8, 6, 8)));
        tf.setBackground(Color.WHITE);
        return tf;
    }

    private void estilizarHeader(JTable tabla, Color bg, Color fg) {
        JTableHeader header = tabla.getTableHeader();
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            { setOpaque(true); setHorizontalAlignment(SwingConstants.LEFT); setBorder(new EmptyBorder(6, 8, 6, 8)); }
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                l.setBackground(bg);
                l.setForeground(fg);
                l.setFont(F_BOLD);
                return l;
            }
        });
    }

    private JComboBox<String> styledCombo(String[] items) {
        JComboBox<String> cb = new JComboBox<>(items);
        cb.setFont(F_LABEL);
        cb.setBackground(Color.WHITE);
        cb.setBorder(BorderFactory.createLineBorder(new Color(180,190,210)));
        return cb;
    }

    private JComboBox<String> styledSelectCombo() {
        JComboBox<String> cb = styledCombo(new String[0]);
        cb.setEditable(false);
        return cb;
    }

    private void refrescarCombo(JComboBox<String> cb, java.util.List<String> items) {
        if (cb == null) return;
        Object sel = cb.getSelectedItem();
        DefaultComboBoxModel<String> modelo = new DefaultComboBoxModel<>(items.toArray(new String[0]));
        cb.setModel(modelo);
        if (sel != null && items.contains(sel)) cb.setSelectedItem(sel);
        else if (modelo.getSize() > 0) cb.setSelectedIndex(0);
    }

    private String comboTexto(JComboBox<String> cb) {
        Object v = cb.getSelectedItem();
        return v == null ? "" : v.toString().trim();
    }

    private void actualizarCombosProductos() {
        java.util.List<String> nombres = inventario.listar().stream().map(p -> p.nombre).collect(Collectors.toList());
        refrescarCombo(cbActNombre, nombres);
        refrescarCombo(cbElimNombre, nombres);
        refrescarCombo(cbBusNombre, nombres);
        refrescarCombo(cbCmp1, nombres);
        refrescarCombo(cbCmp2, nombres);
        refrescarCombo(cbCmp3, nombres);
        refrescarCombo(cbVentaNombre, nombres);
        refrescarCombo(cbPedProducto, nombres);
    }

    private void actualizarCombosProveedores() {
        java.util.List<String> codigos = inventario.listarProveedores().stream().map(pr -> pr.codigo).collect(Collectors.toList());
        if (cbProvCodigo != null) {
            Object sel = cbProvCodigo.getSelectedItem();
            cbProvCodigo.setModel(new DefaultComboBoxModel<>(codigos.toArray(new String[0])));
            if (sel != null) cbProvCodigo.setSelectedItem(sel);
        }
        refrescarCombo(cbPedProveedor, codigos);
    }

    private void actualizarCombosPedidos() {
        java.util.List<String> ids = inventario.listarPedidos().stream().map(p -> String.valueOf(p.idPedido)).collect(Collectors.toList());
        refrescarCombo(cbPedId, ids);
    }

    private JLabel fieldLabel(String txt) {
        JLabel l = new JLabel(txt);
        l.setFont(F_LABEL); l.setForeground(new Color(60,70,90));
        return l;
    }

    private GridBagConstraints gbc(int x, int y, int w, double wx) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridx=x; g.gridy=y; g.gridwidth=w; g.weightx=wx;
        g.fill=GridBagConstraints.HORIZONTAL; g.insets=new Insets(5,5,5,5);
        return g;
    }

    private JScrollPane wrapScroll(JPanel p) {
        JScrollPane sc = new JScrollPane(p);
        sc.setBorder(null);
        sc.getViewport().setBackground(C_BG);
        return sc;
    }

    private JScrollPane buildPanelAgregar() {
        JPanel card = cardPanel("Agregar", C_GREEN);
        tfNombre    = styledField(20); tfCantidad = styledField(20); tfPrecio = styledField(20);
        cbCategoria = styledCombo(CATEGORIAS);
        cbPlataforma= styledCombo(PLATAFORMAS);

        JLabel header = new JLabel("Agregar nuevo producto");
        header.setFont(new Font("Segoe UI", Font.BOLD, 15));
        header.setForeground(C_GREEN);
        card.add(header, gbc(0,0,2,1));
        card.add(new JSeparator(), gbc(0,1,2,1));

        String[] labs = {"Nombre del producto:","Categoría:","Plataforma:","Cantidad inicial:","Precio unitario (S/):"};
        Component[] flds = {tfNombre, cbCategoria, cbPlataforma, tfCantidad, tfPrecio};
        for (int i=0;i<labs.length;i++) {
            card.add(fieldLabel(labs[i]), gbc(0,i+2,1,0));
            GridBagConstraints g2 = gbc(1,i+2,1,1); card.add(flds[i], g2);
        }

        JButton btnAgregar = primaryBtn("Agregar Producto", C_GREEN);
        card.add(btnAgregar, gbc(0,7,2,1));
        btnAgregar.addActionListener(e -> accionAgregar());

        JButton btnBurbuja = primaryBtn("Ordenar por precio (Burbuja)", new Color(80,100,140));
        card.add(btnBurbuja, gbc(0,8,2,1));
        btnBurbuja.addActionListener(e -> {
            List<Producto> lista = inventario.lista.aLista();
            boolean cambio; do { cambio=false;
                for (int i=0;i<lista.size()-1;i++) if (lista.get(i).precioUnitario > lista.get(i+1).precioUnitario) {
                    Producto tmp=lista.get(i); lista.set(i,lista.get(i+1)); lista.set(i+1,tmp); cambio=true;
                }
            } while(cambio);
            reordenarListaDoble(lista); refrescarTabla(); log("Productos ordenados por precio (Burbuja).");
        });

        JPanel wrap = new JPanel(new BorderLayout()); wrap.setBackground(C_BG);
        wrap.add(card, BorderLayout.NORTH); return wrapScroll(wrap);
    }

    private JScrollPane buildPanelEliminar() {
        JPanel card = cardPanel("Eliminar", C_RED);
        cbElimNombre = styledSelectCombo();

        JLabel header = new JLabel("Eliminar producto");
        header.setFont(new Font("Segoe UI", Font.BOLD, 15)); header.setForeground(C_RED);
        card.add(header, gbc(0,0,2,1));
        card.add(new JSeparator(), gbc(0,1,2,1));
        card.add(fieldLabel("Producto:"), gbc(0,2,1,0));
        card.add(cbElimNombre, gbc(1,2,1,1));

        JButton btnElim = primaryBtn("Eliminar producto", C_RED);
        card.add(btnElim, gbc(0,3,2,1));
        btnElim.addActionListener(e -> {
            String nom = comboTexto(cbElimNombre);
            if (nom.isEmpty()) { log("ERROR: Seleccione un producto."); return; }
            int ok = JOptionPane.showConfirmDialog(this, "¿Eliminar '"+nom+"'?", "Confirmar eliminación", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (ok == JOptionPane.YES_OPTION) {
                log(inventario.eliminar(nom)); refrescarTabla(); actualizarEstadisticas();
                inventario.reconstruirArbolBinarioDemo();
                actualizarVistaArbolBinario(); actualizarVistaABB(); actualizarVistaAVL();
            }
        });

        card.add(new JSeparator(), gbc(0,4,2,1));
        JLabel lblPila = new JLabel("Operaciones con Pila (deshacer):"); lblPila.setFont(F_BOLD); lblPila.setForeground(C_ORANGE);
        card.add(lblPila, gbc(0,5,2,1));

        JButton btnDeshacer = primaryBtn("Deshacer eliminación", C_ORANGE);
        card.add(btnDeshacer, gbc(0,6,2,1));
        btnDeshacer.addActionListener(e -> {
            log(inventario.deshacerEliminacion()); refrescarTabla(); actualizarEstadisticas();
            inventario.reconstruirArbolBinarioDemo();
            actualizarVistaArbolBinario(); actualizarVistaABB(); actualizarVistaAVL();
        });

        JButton btnVerPila = primaryBtn("Ver último eliminado (peek)", new Color(120,80,160));
        card.add(btnVerPila, gbc(0,7,2,1));
        btnVerPila.addActionListener(e -> {
            if (inventario.pilaDeshacer.estaVacia()) { log("Pila vacía — ningún producto eliminado."); return; }
            Producto pu = inventario.pilaDeshacer.tope();
            log("Tope de pila: "+pu.nombre+" | "+pu.categoria+" | Cant: "+pu.cantidad+" | S/"+pu.precioUnitario);
        });

        JPanel wrap = new JPanel(new BorderLayout()); wrap.setBackground(C_BG);
        wrap.add(card, BorderLayout.NORTH); return wrapScroll(wrap);
    }

    private JScrollPane buildPanelActualizar() {
        JPanel card = cardPanel("Actualizar", C_ACCENT);
        cbActNombre=styledSelectCombo(); tfActCantidad=styledField(20); tfActPrecio=styledField(20);
        cbActCategoria=styledCombo(CATEGORIAS); cbActPlataforma=styledCombo(PLATAFORMAS);

        JLabel header = new JLabel("Actualizar producto existente");
        header.setFont(new Font("Segoe UI", Font.BOLD, 15)); header.setForeground(C_ACCENT);
        card.add(header, gbc(0,0,2,1));
        card.add(new JSeparator(), gbc(0,1,2,1));

        String[] labs={"Producto:","Nueva categoría:","Nueva plataforma:","Nueva cantidad:","Nuevo precio (S/):"};
        Component[] flds={cbActNombre,cbActCategoria,cbActPlataforma,tfActCantidad,tfActPrecio};
        for(int i=0;i<labs.length;i++){card.add(fieldLabel(labs[i]),gbc(0,i+2,1,0));card.add(flds[i],gbc(1,i+2,1,1));}

        JButton btnAct = primaryBtn("Actualizar producto", C_ACCENT);
        card.add(btnAct, gbc(0,7,2,1));
        btnAct.addActionListener(e -> {
            try {
                String nom=comboTexto(cbActNombre);
                if(nom.isEmpty()){log("ERROR: Seleccione un producto.");return;}
                int cant=Integer.parseInt(tfActCantidad.getText().trim());
                double pre=Double.parseDouble(tfActPrecio.getText().trim());
                Producto prod = inventario.lista.obtener(nom);
                if (prod==null){log("ERROR: Producto '"+nom+"' no encontrado.");return;}
                prod.categoria  = (String)cbActCategoria.getSelectedItem();
                prod.plataforma = (String)cbActPlataforma.getSelectedItem();
                log(inventario.editar(nom,cant,pre));
                refrescarTabla(); actualizarArbolCategorias(); actualizarEstadisticas();
            } catch(NumberFormatException ex){log("ERROR: Cantidad y precio deben ser números.");}
        });

        JPanel wrap=new JPanel(new BorderLayout()); wrap.setBackground(C_BG);
        wrap.add(card,BorderLayout.NORTH); return wrapScroll(wrap);
    }

    private JScrollPane buildPanelBuscar() {
        JPanel card = cardPanel("Buscar", new Color(52,73,94));
        cbBusNombre=styledSelectCombo(); cbBusCategoria=styledCombo(CATEGORIAS);
        tfRangoMin=styledField(9); tfRangoMax=styledField(9);

        JLabel header=new JLabel("Buscar producto");
        header.setFont(new Font("Segoe UI",Font.BOLD,15)); header.setForeground(new Color(52,73,94));
        card.add(header,gbc(0,0,2,1)); card.add(new JSeparator(),gbc(0,1,2,1));

        JLabel lbl1=new JLabel("Algoritmos: AVL O(log n)  +  Levenshtein (fuzzy)"); lbl1.setFont(F_SMALL); lbl1.setForeground(Color.GRAY);
        card.add(lbl1,gbc(0,2,2,1));
        card.add(fieldLabel("Producto:"),gbc(0,3,1,0)); card.add(cbBusNombre,gbc(1,3,1,1));
        JButton btnNom=primaryBtn("Buscar por nombre",C_ACCENT); card.add(btnNom,gbc(0,4,2,1));
        btnNom.addActionListener(e->{
            String nom=comboTexto(cbBusNombre); if(nom.isEmpty())return;
            inventario.historial.agregar(nom); actualizarHistorial();
            Producto p=inventario.avl.buscar(nom);
            if(p!=null){log("AVL — Encontrado: "+p.nombre+" | "+p.categoria+" | Cant: "+p.cantidad+" | S/"+String.format("%.2f",p.precioUnitario));}
            else {
                List<Producto> fz=Busqueda.fuzzy(inventario.listar(),nom,3);
                if(fz.isEmpty())log("No encontrado ni con Levenshtein: "+nom);
                else{log("No exacto. Sugerencias fuzzy (Levenshtein):"); fz.forEach(x->log("    → "+x.nombre+" | S/"+String.format("%.2f",x.precioUnitario)));}
            }
        });

        card.add(new JSeparator(),gbc(0,5,2,1));
        
        card.add(fieldLabel("Categoría:"),gbc(0,6,1,0)); card.add(cbBusCategoria,gbc(1,6,1,1));
        JButton btnCat=primaryBtn("Buscar por categoría",new Color(80,100,160)); card.add(btnCat,gbc(0,7,2,1));
        btnCat.addActionListener(e->{
            String cat=(String)cbBusCategoria.getSelectedItem();
            inventario.historial.agregar(cat); actualizarHistorial();
            List<Producto> res=inventario.listar().stream().filter(x->x.categoria.equalsIgnoreCase(cat)).collect(Collectors.toList());
            if(res.isEmpty())log("Sin productos en categoría: "+cat);
            else{log(res.size()+"producto(s) en '"+cat+"':"); res.forEach(x->log("  → "+x.nombre+" | Cant: "+x.cantidad+" | S/"+String.format("%.2f",x.precioUnitario)));}
        });

        card.add(new JSeparator(),gbc(0,8,2,1));
        
        JLabel lblR=new JLabel("Rango de precio (Búsqueda binaria O(n)):"); lblR.setFont(F_BOLD); lblR.setForeground(new Color(52,73,94));
        card.add(lblR,gbc(0,9,2,1));
        JPanel panelRango=new JPanel(new FlowLayout(FlowLayout.LEFT,4,0)); panelRango.setOpaque(false);
        panelRango.add(new JLabel("S/ Min:")); panelRango.add(tfRangoMin);
        panelRango.add(new JLabel("S/ Max:")); panelRango.add(tfRangoMax);
        card.add(panelRango,gbc(0,10,2,1));
        JButton btnRng=primaryBtn("Buscar por rango de precio",new Color(39,130,100)); card.add(btnRng,gbc(0,11,2,1));
        btnRng.addActionListener(e->{
            try{
                double min=Double.parseDouble(tfRangoMin.getText().trim());
                double max=Double.parseDouble(tfRangoMax.getText().trim());
                List<Producto> res=Busqueda.porRangoPrecio(inventario.listar(),min,max);
                if(res.isEmpty())log("Sin productos entre S/"+min+"y S/"+max);
                else{log(res.size()+"producto(s) entre S/"+min+"y S/"+max+":"); res.forEach(x->log("  → "+x.nombre+" | S/"+String.format("%.2f",x.precioUnitario)));}
            }catch(NumberFormatException ex){log("ERROR: Ingrese precios válidos.");}
        });

        JPanel wrap=new JPanel(new BorderLayout()); wrap.setBackground(C_BG);
        wrap.add(card,BorderLayout.NORTH); return wrapScroll(wrap);
    }

   

    private JScrollPane buildPanelVentas() {
        JPanel card=cardPanel("Ventas",C_ORANGE);
        cbVentaNombre=styledSelectCombo(); tfVentaCantidad=styledField(20);
        cbVentaPrioridad=styledCombo(new String[]{"1 - Urgente","2 - Normal","3 - Programada"});
        cbVentaPrioridad.setSelectedIndex(1); // Normal por defecto

        JLabel header=new JLabel("Gestión de ventas (Cola con Prioridad + FIFO)");
        header.setFont(new Font("Segoe UI",Font.BOLD,15)); header.setForeground(C_ORANGE);
        card.add(header,gbc(0,0,2,1)); card.add(new JSeparator(),gbc(0,1,2,1));
        card.add(fieldLabel("Producto:"),gbc(0,2,1,0)); card.add(cbVentaNombre,gbc(1,2,1,1));
        card.add(fieldLabel("Cantidad a vender:"),gbc(0,3,1,0)); card.add(tfVentaCantidad,gbc(1,3,1,1));
        card.add(fieldLabel("Prioridad del turno:"),gbc(0,4,1,0)); card.add(cbVentaPrioridad,gbc(1,4,1,1));

        JButton btnEnc=primaryBtn("Encolar venta",C_ORANGE); card.add(btnEnc,gbc(0,5,2,1));
        btnEnc.addActionListener(e->{
            String nom=comboTexto(cbVentaNombre); if(nom.isEmpty()){log("ERROR: Seleccione un producto.");return;}
            try{
                int cant=Integer.parseInt(tfVentaCantidad.getText().trim());
                int prioridad=cbVentaPrioridad.getSelectedIndex()+1;
                log(inventario.encolarVenta(nom,cant,prioridad));
                tfVentaCantidad.setText("");
                refrescarTabla(); actualizarEstadisticas(); refrescarTablaColaVentas();
            }catch(NumberFormatException ex){log("ERROR: Cantidad debe ser número entero.");}
        });

        card.add(new JSeparator(),gbc(0,6,2,1));
        JButton btnVer=primaryBtn("Ver próximo turno (peek cola)",new Color(180,100,20)); card.add(btnVer,gbc(0,7,2,1));
        btnVer.addActionListener(e->{
            VentaPendiente pv=inventario.verProximaVenta();
            if(pv==null)log("Cola vacía — sin turnos pendientes."); else log("Próximo en atenderse: "+pv);
        });
        JButton btnAten=primaryBtn("Atender siguiente turno (poll cola)",C_GREEN); card.add(btnAten,gbc(0,8,2,1));
        btnAten.addActionListener(e->{
            log(inventario.procesarSiguienteVenta());
            refrescarTabla(); actualizarRanking(); actualizarEstadisticas(); refrescarTablaColaVentas();
        });

        JPanel norte=new JPanel(new BorderLayout()); norte.setBackground(C_BG); norte.add(card,BorderLayout.NORTH);

        JPanel panelCola=new JPanel(new BorderLayout(6,6)); panelCola.setBackground(C_BG);
        panelCola.setBorder(new EmptyBorder(6,10,10,10));
        JLabel hdrCola=new JLabel("Cola de espera (orden real de atención: prioridad → FIFO)");
        hdrCola.setFont(F_BOLD); hdrCola.setForeground(C_ORANGE);
        JLabel subCola=new JLabel("El stock del inventario NO cambia al encolar — solo se descuenta al Atender el turno.");
        subCola.setFont(F_SMALL); subCola.setForeground(new Color(120,80,20));
        lblColaVentasInfo=new JLabel("0 turno(s) en espera.");
        lblColaVentasInfo.setFont(F_SMALL); lblColaVentasInfo.setForeground(new Color(120,80,20));
        JPanel norteCola=new JPanel(); norteCola.setLayout(new BoxLayout(norteCola,BoxLayout.Y_AXIS)); norteCola.setBackground(C_BG);
        norteCola.add(hdrCola); norteCola.add(subCola); norteCola.add(lblColaVentasInfo);
        panelCola.add(norteCola,BorderLayout.NORTH);

        tablaColaVentas=new JTable(new DefaultTableModel(new String[]{"#Turno","Producto","Cant.","Prioridad"},0){
            public boolean isCellEditable(int r,int c){return false;}
        }){
            public Component prepareRenderer(TableCellRenderer r,int row,int col){
                Component c=super.prepareRenderer(r,row,col); if(!isRowSelected(row))c.setBackground(row%2==0?Color.WHITE:C_ROW_ALT); return c;
            }
        };
        tablaColaVentas.setFont(F_LABEL); tablaColaVentas.setRowHeight(24); tablaColaVentas.setShowGrid(false);
        estilizarHeader(tablaColaVentas, C_ORANGE, Color.WHITE);
        tablaColaVentas.getTableHeader().setFont(F_BOLD);
        JScrollPane scCola=new JScrollPane(tablaColaVentas); scCola.setBorder(BorderFactory.createLineBorder(new Color(230,190,150)));
        scCola.setPreferredSize(new Dimension(100,220));
        panelCola.add(scCola,BorderLayout.CENTER);

        JPanel wrap=new JPanel(new BorderLayout()); wrap.setBackground(C_BG);
        wrap.add(norte,BorderLayout.NORTH); wrap.add(panelCola,BorderLayout.CENTER);
        return wrapScroll(wrap);
    }

    private JPanel buildPanelRanking() {
        JPanel p=new JPanel(new BorderLayout(8,8)); p.setBackground(C_BG); p.setBorder(new EmptyBorder(10,10,10,10));

        JPanel top=new JPanel(new BorderLayout(8,4)); top.setBackground(C_BG);
        JLabel hdr=new JLabel("Ranking de ventas por categoría (mín. "+estructuras.RankingVentas.MIN_VENTAS_RANKING+" unidades vendidas)");
        hdr.setFont(new Font("Segoe UI",Font.BOLD,14)); hdr.setForeground(C_PURPLE);
        top.add(hdr,BorderLayout.NORTH);

        JPanel filtro=new JPanel(new FlowLayout(FlowLayout.LEFT,6,4)); filtro.setBackground(C_BG);
        JLabel lblCat=new JLabel("Categoría:"); lblCat.setFont(F_LABEL);
        comboCategoriaRanking=new JComboBox<>(); comboCategoriaRanking.setFont(F_LABEL);
        comboCategoriaRanking.addItem("Todas las categorías (Top 5 c/u)");
        filtro.add(lblCat); filtro.add(comboCategoriaRanking);
        top.add(filtro,BorderLayout.SOUTH);
        p.add(top,BorderLayout.NORTH);

        tablaRanking=new JTable(new DefaultTableModel(new String[]{"#","Categoría","Nombre","Plataforma","Vendido","Precio S/"},0){public boolean isCellEditable(int r,int c){return false;}}) {
            public Component prepareRenderer(TableCellRenderer r,int row,int col){
                Component c=super.prepareRenderer(r,row,col); if(!isRowSelected(row))c.setBackground(row%2==0?Color.WHITE:C_ROW_ALT); return c;
            }
        };
        tablaRanking.setFont(F_LABEL); tablaRanking.setRowHeight(26); tablaRanking.setShowGrid(false);
        estilizarHeader(tablaRanking, C_PURPLE, Color.WHITE);
        tablaRanking.getTableHeader().setFont(F_BOLD);
        JScrollPane sc=new JScrollPane(tablaRanking); sc.setBorder(BorderFactory.createLineBorder(new Color(200,180,220)));
        p.add(sc,BorderLayout.CENTER);
        JButton btn=primaryBtn("Actualizar ranking",C_PURPLE); p.add(btn,BorderLayout.SOUTH); btn.addActionListener(e->actualizarRanking());
        comboCategoriaRanking.addActionListener(e->actualizarRanking());
        return p;
    }

    private JPanel buildPanelFavoritos() {
        JPanel p=new JPanel(new BorderLayout(8,8)); p.setBackground(C_BG); p.setBorder(new EmptyBorder(10,10,10,10));
        JLabel hdr=new JLabel("Favoritos / Wishlist + Recomendaciones (Grafo)"); hdr.setFont(new Font("Segoe UI",Font.BOLD,14)); hdr.setForeground(new Color(180,130,0));
        p.add(hdr,BorderLayout.NORTH);
        modeloFav=new DefaultListModel<>();
        JList<String> listaFav=new JList<>(modeloFav);
        listaFav.setFont(F_LABEL); listaFav.setBackground(Color.WHITE); listaFav.setSelectionBackground(new Color(255,230,100,120));
        listaFav.setCellRenderer((list,val,idx,sel,focus)->{
            JLabel l=new JLabel(" "+val); l.setFont(F_LABEL); l.setOpaque(true);
            l.setBackground(sel?new Color(255,220,80):idx%2==0?Color.WHITE:new Color(255,250,235)); l.setBorder(new EmptyBorder(5,8,5,8)); return l;
        });
        JScrollPane sc=new JScrollPane(listaFav); sc.setBorder(BorderFactory.createLineBorder(new Color(220,200,120)));
        p.add(sc,BorderLayout.CENTER);
        tfFavNombre=styledField(14);
        JPanel bottom=new JPanel(new FlowLayout(FlowLayout.LEFT,6,4)); bottom.setBackground(C_BG);
        bottom.add(fieldLabel("Producto:")); bottom.add(tfFavNombre);
        JButton btnAdd=primaryBtn("Agregar",new Color(200,160,0));
        JButton btnDel=primaryBtn("Quitar",C_RED);
        JButton btnRec=primaryBtn("Recomendar (Grafo)",C_ACCENT);
        bottom.add(btnAdd); bottom.add(btnDel); bottom.add(btnRec);
        p.add(bottom,BorderLayout.SOUTH);
        btnAdd.addActionListener(e->{
            String nom=tfFavNombre.getText().trim(); if(nom.isEmpty())return;
            if(inventario.favoritos.agregar(nom)){modeloFav.addElement(nom);log("Agregado a favoritos: "+nom);}
            else log("Ya está en favoritos: "+nom); tfFavNombre.setText("");
        });
        btnDel.addActionListener(e->{
            String sel=listaFav.getSelectedValue(); if(sel==null)return;
            inventario.favoritos.eliminar(sel); modeloFav.removeElement(sel); log("Quitado de favoritos: "+sel);
        });
        btnRec.addActionListener(e->{
            String sel=listaFav.getSelectedValue(); if(sel==null){log("Selecciona un producto de favoritos.");return;}
            List<String> favs=inventario.favoritos.obtener();
            for(int i=0;i<favs.size();i++) for(int j=i+1;j<favs.size();j++) inventario.grafo.conectar(favs.get(i),favs.get(j));
            List<String> recs=inventario.grafo.recomendar(sel);
            if(recs.isEmpty())log("Sin recomendaciones adicionales para: "+sel);
            else{log("Recomendaciones para '"+sel+"' (Grafo DFS):"); recs.forEach(r->log(" → "+r));}
        });
        return p;
    }

    
    
    private JPanel buildPanelHistorial() {
        JPanel p=new JPanel(new BorderLayout(8,8)); p.setBackground(C_BG); p.setBorder(new EmptyBorder(10,10,10,10));
        JLabel hdr=new JLabel("Historial de búsquedas (Cola circular — máx. 8)"); hdr.setFont(new Font("Segoe UI",Font.BOLD,14)); hdr.setForeground(new Color(100,140,80));
        p.add(hdr,BorderLayout.NORTH);
        modeloHistorial=new DefaultListModel<>();
        JList<String> lista=new JList<>(modeloHistorial);
        lista.setFont(F_LABEL); lista.setBackground(Color.WHITE);
        lista.setCellRenderer((list,val,idx,sel,focus)->{
            JLabel l=new JLabel(" "+val); l.setFont(F_LABEL); l.setOpaque(true);
            l.setBackground(sel?new Color(200,230,200):idx%2==0?Color.WHITE:new Color(240,248,240)); l.setBorder(new EmptyBorder(6,8,6,8)); return l;
        });
        JScrollPane sc=new JScrollPane(lista); sc.setBorder(BorderFactory.createLineBorder(new Color(180,210,160)));
        p.add(sc,BorderLayout.CENTER);
        JButton btnLimpiar=primaryBtn("Limpiar historial",C_RED); p.add(btnLimpiar,BorderLayout.SOUTH);
        btnLimpiar.addActionListener(e->{modeloHistorial.clear();log("Historial limpiado.");});
        return p;
    }

  
   
    private JPanel buildPanelMatriz() {
        JPanel p = new JPanel(new BorderLayout(10,10));
        p.setBackground(C_BG);
        p.setBorder(new EmptyBorder(10,10,10,10));

        JPanel head = new JPanel(new BorderLayout());
        head.setBackground(C_BG);
        JLabel hdr = new JLabel("Almacén físico — Matriz " + MatrizAlmacen.ESTANTES + " estantes × " + MatrizAlmacen.POSICIONES + " posiciones");
        hdr.setFont(new Font("Segoe UI", Font.BOLD, 14));
        hdr.setForeground(C_HEADER);
        head.add(hdr, BorderLayout.WEST);
        lblMatrizOcupacion = new JLabel("");
        lblMatrizOcupacion.setFont(F_BOLD);
        lblMatrizOcupacion.setForeground(C_ACCENT);
        head.add(lblMatrizOcupacion, BorderLayout.EAST);
        p.add(head, BorderLayout.NORTH);

        int E = MatrizAlmacen.ESTANTES, POS = MatrizAlmacen.POSICIONES;
        JPanel grid = new JPanel(new GridBagLayout());
        grid.setBackground(Color.WHITE);
        grid.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200,210,225)),
                new EmptyBorder(8,8,8,8)));
        celdasBtn = new JButton[E][POS];

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(2,2,2,2);
        g.fill = GridBagConstraints.BOTH;
        g.weightx = 1; g.weighty = 1;

        g.gridy = 0;
        g.gridx = 0;
        JLabel corner = new JLabel(""); grid.add(corner, g);
        for (int c = 0; c < POS; c++) {
            g.gridx = c + 1;
            JLabel lc = new JLabel("Pos " + c, SwingConstants.CENTER);
            lc.setFont(F_SMALL); lc.setForeground(new Color(100,110,130));
            grid.add(lc, g);
        }

      
        for (int visualRow = 0; visualRow < E; visualRow++) {
            final int fila = E - 1 - visualRow;
            g.gridy = visualRow + 1;
            g.gridx = 0;
            JLabel lr = new JLabel(" Estante " + fila + " ");
            lr.setFont(F_BOLD); lr.setForeground(C_HEADER);
            grid.add(lr, g);
            for (int col = 0; col < POS; col++) {
                final int c = col;
                JButton b = new JButton();
                b.setFont(new Font("Segoe UI", Font.PLAIN, 10));
                b.setFocusPainted(false);
                b.setMargin(new Insets(2,2,2,2));
                b.setPreferredSize(new Dimension(90, 54));
                b.addActionListener(e -> seleccionarCeldaMatriz(fila, c));
                celdasBtn[fila][col] = b;
                g.gridx = col + 1;
                grid.add(b, g);
            }
        }

        p.add(grid, BorderLayout.CENTER);

       
        JPanel south = new JPanel(new BorderLayout(8,8));
        south.setBackground(C_BG);

      
        JPanel legend = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));
        legend.setBackground(C_BG);
        legend.add(swatch(new Color(220,245,225), "Libre"));
        legend.add(swatch(new Color(255,205,200), "Ocupada"));
        legend.add(swatch(new Color(255,225,120), "Seleccionada"));
        south.add(legend, BorderLayout.NORTH);

       
        JPanel controles = new JPanel(new GridBagLayout());
        controles.setBackground(Color.WHITE);
        controles.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(210,220,235)),
                new EmptyBorder(10,10,10,10)));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(4,4,4,4); gc.anchor = GridBagConstraints.WEST; gc.fill = GridBagConstraints.HORIZONTAL;

        lblMatrizInfo = new JLabel("Selecciona una celda de la matriz.");
        lblMatrizInfo.setFont(F_BOLD); lblMatrizInfo.setForeground(C_HEADER);
        gc.gridx=0; gc.gridy=0; gc.gridwidth=4; gc.weightx=1;
        controles.add(lblMatrizInfo, gc);

        gc.gridwidth=1; gc.weightx=0;
        gc.gridx=0; gc.gridy=1;
        controles.add(fieldLabel("Producto:"), gc);

        cbMatrizProducto = new JComboBox<>();
        cbMatrizProducto.setPreferredSize(new Dimension(240, 26));
        gc.gridx=1; gc.gridy=1; gc.weightx=1;
        controles.add(cbMatrizProducto, gc);

        JButton btnUbicar = primaryBtn("Ubicar en celda", C_GREEN);
        JButton btnLiberar = primaryBtn("Liberar celda", C_RED);
        JButton btnActualizar = primaryBtn("Actualizar vista", C_ACCENT);
        gc.gridx=2; gc.gridy=1; gc.weightx=0; controles.add(btnUbicar, gc);
        gc.gridx=3; gc.gridy=1; controles.add(btnLiberar, gc);
        gc.gridx=4; gc.gridy=1; controles.add(btnActualizar, gc);

        btnUbicar.addActionListener(e -> {
            if (matrizSelFila < 0) { log("Matriz: primero selecciona una celda."); return; }
            String nom = (String) cbMatrizProducto.getSelectedItem();
            if (nom == null || nom.isEmpty()) { log("Matriz: selecciona un producto."); return; }
            Producto prod = null;
            for (Producto pr : inventario.listar()) if (pr.nombre.equals(nom)) { prod = pr; break; }
            if (prod == null) { log("Matriz: producto no encontrado: " + nom); return; }
            
            MatrizAlmacen.Ubicacion actual = inventario.almacen.ubicacionDe(nom);
            if (actual != null) inventario.almacen.liberar(actual.fila, actual.columna);
            if (inventario.almacen.asignar(matrizSelFila, matrizSelCol, prod)) {
                log("Matriz: '" + nom + "' ubicado en estante " + matrizSelFila + ", posición " + matrizSelCol + ".");
            } else {
                // reponer la ubicación anterior si falla
                if (actual != null) inventario.almacen.asignar(actual.fila, actual.columna, prod);
                log("Matriz: no se pudo ubicar (celda ocupada).");
            }
            refrescarMatriz();
        });

        btnLiberar.addActionListener(e -> {
            if (matrizSelFila < 0) { log("Matriz: primero selecciona una celda."); return; }
            Producto lib = inventario.almacen.liberar(matrizSelFila, matrizSelCol);
            if (lib != null) log("Matriz: celda [" + matrizSelFila + "," + matrizSelCol + "] liberada (contenía '" + lib.nombre + "').");
            else log("Matriz: la celda ya estaba libre.");
            refrescarMatriz();
        });

        btnActualizar.addActionListener(e -> refrescarMatriz());

        south.add(controles, BorderLayout.CENTER);
        p.add(south, BorderLayout.SOUTH);

        p.addHierarchyListener(ev -> {
            if ((ev.getChangeFlags() & java.awt.event.HierarchyEvent.SHOWING_CHANGED) != 0 && p.isShowing()) {
                refrescarMatriz();
            }
        });

        refrescarMatriz();
        return p;
    }

    private JPanel swatch(Color color, String texto) {
        JPanel w = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        w.setBackground(C_BG);
        JPanel cuadro = new JPanel();
        cuadro.setPreferredSize(new Dimension(16, 16));
        cuadro.setBackground(color);
        cuadro.setBorder(BorderFactory.createLineBorder(new Color(150,160,180)));
        JLabel lbl = new JLabel(texto);
        lbl.setFont(F_SMALL);
        w.add(cuadro); w.add(lbl);
        return w;
    }

    private void seleccionarCeldaMatriz(int fila, int col) {
        matrizSelFila = fila; matrizSelCol = col;
        Producto p = inventario.almacen.celda(fila, col);
        if (p == null) {
            lblMatrizInfo.setText("Celda [Estante " + fila + ", Posición " + col + "] — LIBRE");
        } else {
            lblMatrizInfo.setText("Celda [Estante " + fila + ", Posición " + col + "] — Ocupada por: "
                    + p.nombre + "  (stock: " + p.cantidad + ")");
        }
        refrescarMatriz();
    }

    private void refrescarMatriz() {
        if (celdasBtn == null) return;
        int E = MatrizAlmacen.ESTANTES, POS = MatrizAlmacen.POSICIONES;
        Color libre     = new Color(220,245,225);
        Color ocupada   = new Color(255,205,200);
        Color seleccion = new Color(255,225,120);
        for (int f = 0; f < E; f++) {
            for (int c = 0; c < POS; c++) {
                JButton b = celdasBtn[f][c];
                if (b == null) continue;
                Producto p = inventario.almacen.celda(f, c);
                boolean sel = (f == matrizSelFila && c == matrizSelCol);
                if (p == null) {
                    b.setText("<html><center>·<br><font color='#8a94a6'>libre</font></center></html>");
                    b.setBackground(sel ? seleccion : libre);
                } else {
                    String nombre = p.nombre;
                    String corto = nombre.length() > 14 ? nombre.substring(0, 13) + "…" : nombre;
                    b.setText("<html><center><b>" + corto + "</b><br><font color='#555'>x" + p.cantidad + "</font></center></html>");
                    b.setBackground(sel ? seleccion : ocupada);
                    b.setToolTipText(nombre + " — stock: " + p.cantidad);
                }
                b.setOpaque(true);
                b.setBorder(BorderFactory.createLineBorder(sel ? new Color(200,150,0) : new Color(200,210,225)));
            }
        }
        if (lblMatrizOcupacion != null) {
            int oc = inventario.almacen.celdasOcupadas();
            int total = inventario.almacen.capacidadTotal();
            int pct = total == 0 ? 0 : (oc * 100) / total;
            lblMatrizOcupacion.setText("Ocupación: " + oc + " / " + total + "  (" + pct + "%)");
        }
       
        if (cbMatrizProducto != null) {
            String prev = (String) cbMatrizProducto.getSelectedItem();
            cbMatrizProducto.removeAllItems();
            for (Producto pr : inventario.listar()) cbMatrizProducto.addItem(pr.nombre);
            if (prev != null) {
                for (int i = 0; i < cbMatrizProducto.getItemCount(); i++) {
                    if (prev.equals(cbMatrizProducto.getItemAt(i))) { cbMatrizProducto.setSelectedIndex(i); break; }
                }
            }
        }
    }



    private JPanel buildPanelCategorias() {
        JPanel p=new JPanel(new BorderLayout(8,8)); p.setBackground(C_BG); p.setBorder(new EmptyBorder(10,10,10,10));
        JLabel hdr=new JLabel("Árbol de categorías (Trie N-ario)"); hdr.setFont(new Font("Segoe UI",Font.BOLD,14)); hdr.setForeground(new Color(39,120,70));
        p.add(hdr,BorderLayout.NORTH);
        arbolCat=new JTree(new DefaultTreeModel(new DefaultMutableTreeNode("Categorías")));
        arbolCat.setFont(F_LABEL); arbolCat.setBackground(Color.WHITE); arbolCat.setRowHeight(24);
        JScrollPane sc=new JScrollPane(arbolCat); sc.setBorder(BorderFactory.createLineBorder(new Color(160,210,170)));
        p.add(sc,BorderLayout.CENTER);
        JButton btn=primaryBtn("Actualizar árbol",new Color(39,120,70)); p.add(btn,BorderLayout.SOUTH);
        btn.addActionListener(e->actualizarArbolCategorias());
        return p;
    }

    private static class PanelDibujoArbol extends JPanel {
        interface ProveedorArbol {
            Object getRaizGenerica();
            Object getIzq(Object nodo);
            Object getDer(Object nodo);
            String getTexto(Object nodo);
        }
        private ProveedorArbol proveedor;
        private final Color colorNodo;
        private final Color colorTexto;
        private java.util.Set<Object> nodosResaltados = new java.util.HashSet<>();

        PanelDibujoArbol(Color colorNodo, Color colorTexto) {
            this.colorNodo = colorNodo; this.colorTexto = colorTexto;
            setBackground(Color.WHITE);
        }
        void setProveedor(ProveedorArbol pr) { this.proveedor = pr; }
        void resaltar(java.util.Set<Object> nodos) { this.nodosResaltados = nodos; repaint(); }

        @Override public Dimension getPreferredSize() {
            int alto = proveedor == null ? 200 : Math.max(220, altura(proveedor.getRaizGenerica()) * 70 + 40);
            return new Dimension(900, alto);
        }
        private int altura(Object n) {
            if (n == null || proveedor == null) return 0;
            return 1 + Math.max(altura(proveedor.getIzq(n)), altura(proveedor.getDer(n)));
        }
        @Override protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            if (proveedor == null) return;
            Object raiz = proveedor.getRaizGenerica();
            if (raiz == null) {
                Graphics2D g = (Graphics2D) g0;
                g.setColor(Color.GRAY);
                g.drawString("(árbol vacío)", 20, 30);
                return;
            }
            Graphics2D g = (Graphics2D) g0;
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int ancho = Math.max(getWidth(), 900);
            dibujar(g, raiz, ancho/2, 36, ancho/4, 1);
        }
        private void dibujar(Graphics2D g, Object n, int x, int y, int dx, int nivel) {
            if (n == null) return;
            Object izq = proveedor.getIzq(n), der = proveedor.getDer(n);
            int siguienteY = y + 68;
            if (izq != null) {
                g.setColor(new Color(170,170,170));
                g.drawLine(x, y, x - dx, siguienteY);
                dibujar(g, izq, x - dx, siguienteY, Math.max(dx/2, 40), nivel+1);
            }
            if (der != null) {
                g.setColor(new Color(170,170,170));
                g.drawLine(x, y, x + dx, siguienteY);
                dibujar(g, der, x + dx, siguienteY, Math.max(dx/2, 40), nivel+1);
            }
            boolean resaltado = nodosResaltados.contains(n);
            g.setColor(resaltado ? new Color(231,76,60) : colorNodo);
            int r = 26;
            g.fillOval(x-r, y-r, r*2, r*2);
            g.setColor(resaltado ? Color.WHITE : colorTexto);
            g.setColor(Color.WHITE);
            g.setFont(new Font("Segoe UI", Font.BOLD, 10));
            String txt = proveedor.getTexto(n);
            if (txt.length() > 12) txt = txt.substring(0,11)+"…";
            FontMetrics fm = g.getFontMetrics();
            g.drawString(txt, x - fm.stringWidth(txt)/2, y + 4);
        }
    }

    private JPanel buildPanelArboles() {
        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBackground(C_BG);
        JTabbedPane sub = new JTabbedPane(JTabbedPane.TOP);
        sub.setFont(F_TAB);
        sub.addTab("Árbol Binario", buildSubPanelArbolBinario());
        sub.addTab("ABB (sin balanceo)", buildSubPanelABB());
        sub.addTab("AVL (auto-balanceado)", buildSubPanelAVL());
        raiz.add(sub, BorderLayout.CENTER);
        return raiz;
    }

    private JPanel buildSubPanelArbolBinario() {
        JPanel p = new JPanel(new BorderLayout(8,8)); p.setBackground(C_BG); p.setBorder(new EmptyBorder(10,10,10,10));

        JLabel hdr = new JLabel("Árbol Binario — jerarquía de categorías del inventario");
        hdr.setFont(new Font("Segoe UI",Font.BOLD,14)); hdr.setForeground(new Color(39,120,70));
        JLabel sub = new JLabel("Estructura jerárquica genérica (máx. 2 hijos por nodo). No es de búsqueda: solo importa la FORMA del árbol y el orden de visita de cada recorrido.");
        sub.setFont(F_SMALL); sub.setForeground(Color.GRAY);
        JPanel north = new JPanel(new BorderLayout()); north.setBackground(C_BG);
        north.add(hdr, BorderLayout.NORTH); north.add(sub, BorderLayout.SOUTH);
        p.add(north, BorderLayout.NORTH);

        panelDibujoBinario = new PanelDibujoArbol(new Color(39,120,70), Color.WHITE);
        JScrollPane scDibujo = new JScrollPane(panelDibujoBinario);
        scDibujo.setBorder(BorderFactory.createLineBorder(new Color(160,210,170)));
        scDibujo.setPreferredSize(new Dimension(0, 320));

        taRecorridosBinario = new JTextArea(8, 40);
        taRecorridosBinario.setFont(F_CONSOLE); taRecorridosBinario.setEditable(false);
        taRecorridosBinario.setBackground(new Color(250,253,250));
        JScrollPane scTxt = new JScrollPane(taRecorridosBinario);
        scTxt.setBorder(BorderFactory.createTitledBorder("Resultados de recorridos"));

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, scDibujo, scTxt);
        split.setResizeWeight(0.6); split.setDividerSize(6); split.setBorder(null);
        p.add(split, BorderLayout.CENTER);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT,6,4)); botones.setBackground(C_BG);
        JButton btnPre = primaryBtn("Preorden (Raíz-Izq-Der)", new Color(39,120,70));
        JButton btnIn  = primaryBtn("Inorden (Izq-Raíz-Der)", new Color(60,140,90));
        JButton btnPost= primaryBtn("Postorden (Izq-Der-Raíz)", new Color(80,160,110));
        JButton btnRefrescar = primaryBtn("Reconstruir desde inventario", new Color(100,100,100));
        botones.add(btnPre); botones.add(btnIn); botones.add(btnPost); botones.add(btnRefrescar);
        p.add(botones, BorderLayout.SOUTH);

        btnPre.addActionListener(e -> {
            List<String> r = inventario.arbolBinarioDemo.preorden();
            taRecorridosBinario.setText("PREORDEN (Raíz, Izquierda, Derecha):\n" + String.join(" → ", r));
            log("Recorrido PREORDEN del árbol binario calculado ("+r.size()+"nodos).");
        });
        btnIn.addActionListener(e -> {
            List<String> r = inventario.arbolBinarioDemo.inorden();
            taRecorridosBinario.setText("INORDEN (Izquierda, Raíz, Derecha):\n" + String.join(" → ", r));
            log("Recorrido INORDEN del árbol binario calculado ("+r.size()+"nodos).");
        });
        btnPost.addActionListener(e -> {
            List<String> r = inventario.arbolBinarioDemo.postorden();
            taRecorridosBinario.setText("POSTORDEN (Izquierda, Derecha, Raíz):\n" + String.join(" → ", r));
            log("Recorrido POSTORDEN del árbol binario calculado ("+r.size()+"nodos).");
        });
        btnRefrescar.addActionListener(e -> {
            inventario.reconstruirArbolBinarioDemo();
            actualizarVistaArbolBinario();
            log("Árbol binario jerárquico reconstruido a partir de las categorías actuales del inventario.");
        });
        return p;
    }

    private JPanel buildSubPanelABB() {
        JPanel p = new JPanel(new BorderLayout(8,8)); p.setBackground(C_BG); p.setBorder(new EmptyBorder(10,10,10,10));

        JLabel hdr = new JLabel("Árbol Binario de Búsqueda (ABB) — indexado de productos por nombre");
        hdr.setFont(new Font("Segoe UI",Font.BOLD,14)); hdr.setForeground(new Color(80,60,140));
        JLabel sub = new JLabel("Almacenamiento indexado SIN balanceo automático: las búsquedas son O(h), donde h depende del orden de inserción.");
        sub.setFont(F_SMALL); sub.setForeground(Color.GRAY);
        JPanel north = new JPanel(new BorderLayout()); north.setBackground(C_BG);
        north.add(hdr, BorderLayout.NORTH); north.add(sub, BorderLayout.SOUTH);
        p.add(north, BorderLayout.NORTH);

        panelDibujoABB = new PanelDibujoArbol(new Color(80,60,140), Color.WHITE);
        JScrollPane scDibujo = new JScrollPane(panelDibujoABB);
        scDibujo.setBorder(BorderFactory.createLineBorder(new Color(200,190,225)));
        scDibujo.setPreferredSize(new Dimension(0, 300));

        taRecorridosABB = new JTextArea(8, 40);
        taRecorridosABB.setFont(F_CONSOLE); taRecorridosABB.setEditable(false);
        taRecorridosABB.setBackground(new Color(252,250,255));
        JScrollPane scTxt = new JScrollPane(taRecorridosABB);
        scTxt.setBorder(BorderFactory.createTitledBorder("Recorridos / resultado de búsqueda"));

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, scDibujo, scTxt);
        split.setResizeWeight(0.6); split.setDividerSize(6); split.setBorder(null);
        p.add(split, BorderLayout.CENTER);

        JPanel sur = new JPanel(); sur.setLayout(new BoxLayout(sur, BoxLayout.Y_AXIS)); sur.setBackground(C_BG);

        JPanel filaBuscar = new JPanel(new FlowLayout(FlowLayout.LEFT,6,4)); filaBuscar.setBackground(C_BG);
        tfABBNombre = styledField(16);
        JButton btnBuscar = primaryBtn("Buscar (con conteo de pasos)", new Color(80,60,140));
        filaBuscar.add(fieldLabel("Producto:")); filaBuscar.add(tfABBNombre); filaBuscar.add(btnBuscar);
        sur.add(filaBuscar);

        JPanel filaEliminar = new JPanel(new FlowLayout(FlowLayout.LEFT,6,4)); filaEliminar.setBackground(C_BG);
        tfABBEliminar = styledField(16);
        JButton btnEliminarABB = primaryBtn("Eliminar del ABB", C_RED);
        filaEliminar.add(fieldLabel("Eliminar:")); filaEliminar.add(tfABBEliminar); filaEliminar.add(btnEliminarABB);
        sur.add(filaEliminar);

        JPanel filaRecorridos = new JPanel(new FlowLayout(FlowLayout.LEFT,6,4)); filaRecorridos.setBackground(C_BG);
        JButton btnPre = primaryBtn("Preorden", new Color(80,60,140));
        JButton btnIn  = primaryBtn("Inorden (orden alfabético)", new Color(100,80,160));
        JButton btnPost= primaryBtn("Postorden", new Color(120,100,180));
        JButton btnReconstruir = primaryBtn("Reconstruir desde inventario", new Color(100,100,100));
        filaRecorridos.add(btnPre); filaRecorridos.add(btnIn); filaRecorridos.add(btnPost); filaRecorridos.add(btnReconstruir);
        sur.add(filaRecorridos);

        lblAlturaABB = new JLabel(" ");
        lblAlturaABB.setFont(F_SMALL); lblAlturaABB.setForeground(new Color(80,60,140));
        lblAlturaABB.setBorder(new EmptyBorder(2,4,4,4));
        sur.add(lblAlturaABB);

        p.add(sur, BorderLayout.SOUTH);

        btnBuscar.addActionListener(e -> {
            String nom = tfABBNombre.getText().trim();
            if (nom.isEmpty()) { log("ERROR: Ingrese un nombre para buscar en el ABB."); return; }
            ArbolBinarioBusqueda.ResultadoBusqueda res = inventario.abb.buscarConTrazo(nom);
            java.util.Set<Object> camino = new java.util.HashSet<>();
          
            java.util.Set<Object> nodosCamino = nodosDelCamino(inventario.abb.getRaiz(), nom);
            panelDibujoABB.resaltar(nodosCamino);
            if (res.producto != null) {
                taRecorridosABB.setText("BÚSQUEDA EN ABB: \"" + nom + "\"\n"
                        + "Encontrado tras " + res.comparaciones + "comparación(es).\n"
                        + "Camino recorrido: " + String.join(" → ", res.camino) + "\n"
                        + "Producto: " + res.producto.nombre + " | " + res.producto.categoria + " | Stock: " + res.producto.cantidad);
                log("ABB — Encontrado: " + res.producto.nombre + "en " + res.comparaciones + "paso(s) (vs. recorrer "+inventario.abb.tamanio()+"en una lista).");
            } else {
                taRecorridosABB.setText("BÚSQUEDA EN ABB: \"" + nom + "\"\n"
                        + "No encontrado tras " + res.comparaciones + "comparación(es).\n"
                        + "Camino recorrido: " + String.join(" → ", res.camino));
                log("ABB — No encontrado: " + nom + " (" + res.comparaciones + "comparaciones).");
            }
        });

        btnEliminarABB.addActionListener(e -> {
            String nom = tfABBEliminar.getText().trim();
            if (nom.isEmpty()) { log("ERROR: Ingrese un nombre para eliminar del ABB."); return; }
            boolean ok = inventario.abb.eliminar(nom);
            log(ok ? ("Eliminado del ABB (estructura local): " + nom)
                   : ("No existe en el ABB: " + nom));
            tfABBEliminar.setText("");
            actualizarVistaABB();
        });

        btnPre.addActionListener(e -> {
            List<Producto> r = inventario.abb.preorden();
            taRecorridosABB.setText("PREORDEN (Raíz, Izquierda, Derecha):\n" + nombres(r));
            panelDibujoABB.resaltar(java.util.Set.of());
            log("ABB — Recorrido PREORDEN calculado (" + r.size() + "productos).");
        });
        btnIn.addActionListener(e -> {
            List<Producto> r = inventario.abb.inorden();
            taRecorridosABB.setText("INORDEN (Izquierda, Raíz, Derecha) — equivale al orden alfabético:\n" + nombres(r));
            panelDibujoABB.resaltar(java.util.Set.of());
            log("ABB — Recorrido INORDEN calculado: productos ordenados alfabéticamente.");
        });
        btnPost.addActionListener(e -> {
            List<Producto> r = inventario.abb.postorden();
            taRecorridosABB.setText("POSTORDEN (Izquierda, Derecha, Raíz):\n" + nombres(r));
            panelDibujoABB.resaltar(java.util.Set.of());
            log("ABB — Recorrido POSTORDEN calculado (" + r.size() + "productos).");
        });
        btnReconstruir.addActionListener(e -> {
            inventario.reconstruirABB();
            actualizarVistaABB();
            log("ABB reconstruido desde el inventario actual (orden de inserción = orden de la lista).");
        });

        return p;
    }

    private JPanel buildSubPanelAVL() {
        JPanel p = new JPanel(new BorderLayout(8,8)); p.setBackground(C_BG); p.setBorder(new EmptyBorder(10,10,10,10));

        JLabel hdr = new JLabel("Árbol AVL — inserción/eliminación con balanceo automático (rotaciones)");
        hdr.setFont(new Font("Segoe UI",Font.BOLD,14)); hdr.setForeground(new Color(0,120,160));
        JLabel sub = new JLabel("Mismo contenido que el inventario, pero AUTOBALANCEADO: el factor de balance de cada nodo nunca supera 1 en valor absoluto.");
        sub.setFont(F_SMALL); sub.setForeground(Color.GRAY);
        JPanel north = new JPanel(new BorderLayout()); north.setBackground(C_BG);
        north.add(hdr, BorderLayout.NORTH); north.add(sub, BorderLayout.SOUTH);
        p.add(north, BorderLayout.NORTH);

        panelDibujoAVL = new PanelDibujoArbol(new Color(0,120,160), Color.WHITE);
        JScrollPane scDibujo = new JScrollPane(panelDibujoAVL);
        scDibujo.setBorder(BorderFactory.createLineBorder(new Color(170,210,225)));
        scDibujo.setPreferredSize(new Dimension(0, 300));

        JPanel panelTextos = new JPanel(new GridLayout(1,2,6,0)); panelTextos.setBackground(C_BG);
        taRecorridosAVL = new JTextArea(8,30);
        taRecorridosAVL.setFont(F_CONSOLE); taRecorridosAVL.setEditable(false); taRecorridosAVL.setBackground(new Color(250,253,255));
        JScrollPane scRec = new JScrollPane(taRecorridosAVL); scRec.setBorder(BorderFactory.createTitledBorder("Recorridos"));

        taBitacoraAVL = new JTextArea(8,30);
        taBitacoraAVL.setFont(F_CONSOLE); taBitacoraAVL.setEditable(false); taBitacoraAVL.setBackground(new Color(255,250,240));
        JScrollPane scBit = new JScrollPane(taBitacoraAVL); scBit.setBorder(BorderFactory.createTitledBorder("Bitácora de rotaciones (evidencia del balanceo)"));

        panelTextos.add(scRec); panelTextos.add(scBit);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, scDibujo, panelTextos);
        split.setResizeWeight(0.55); split.setDividerSize(6); split.setBorder(null);
        p.add(split, BorderLayout.CENTER);

        JPanel sur = new JPanel(); sur.setLayout(new BoxLayout(sur, BoxLayout.Y_AXIS)); sur.setBackground(C_BG);

        JPanel filaCrud = new JPanel(new FlowLayout(FlowLayout.LEFT,6,4)); filaCrud.setBackground(C_BG);
        tfAVLNombre = styledField(14);
        JButton btnInsertarDemo = primaryBtn("Insertar producto de prueba", new Color(0,120,160));
        filaCrud.add(fieldLabel("Nombre nuevo:")); filaCrud.add(tfAVLNombre); filaCrud.add(btnInsertarDemo);
        sur.add(filaCrud);

        JPanel filaElim = new JPanel(new FlowLayout(FlowLayout.LEFT,6,4)); filaElim.setBackground(C_BG);
        tfAVLEliminar = styledField(14);
        JButton btnEliminarAVL = primaryBtn("Eliminar (con rebalanceo)", C_RED);
        filaElim.add(fieldLabel("Eliminar:")); filaElim.add(tfAVLEliminar); filaElim.add(btnEliminarAVL);
        sur.add(filaElim);

        JPanel filaRecorridos = new JPanel(new FlowLayout(FlowLayout.LEFT,6,4)); filaRecorridos.setBackground(C_BG);
        JButton btnPre = primaryBtn("Preorden", new Color(0,120,160));
        JButton btnIn  = primaryBtn("Inorden", new Color(0,140,180));
        JButton btnPost= primaryBtn("Postorden", new Color(0,160,200));
        JButton btnComparar = primaryBtn("Comparar altura ABB vs. AVL", new Color(140,90,0));
        filaRecorridos.add(btnPre); filaRecorridos.add(btnIn); filaRecorridos.add(btnPost); filaRecorridos.add(btnComparar);
        sur.add(filaRecorridos);

        lblComparacionAlturas = new JLabel(" ");
        lblComparacionAlturas.setFont(F_BOLD); lblComparacionAlturas.setForeground(new Color(140,90,0));
        lblComparacionAlturas.setBorder(new EmptyBorder(2,4,4,4));
        sur.add(lblComparacionAlturas);

        p.add(sur, BorderLayout.SOUTH);

        btnInsertarDemo.addActionListener(e -> {
            String nom = tfAVLNombre.getText().trim();
            if (nom.isEmpty()) { log("ERROR: Ingrese un nombre para insertar en el AVL de prueba."); return; }
            Producto nuevo = new Producto(nom, "Otros", "Universal", 1, 0.0);
            int antesRot = inventario.avl.getBitacoraRotaciones().size();
            inventario.avl.insertar(nuevo);
            List<ArbolAVL.EventoRotacion> ultimas = inventario.avl.getUltimaOperacion();
            if (ultimas.isEmpty()) log("AVL — Insertado '"+nom+"' sin necesidad de rotación (ya estaba balanceado).");
            else { for (ArbolAVL.EventoRotacion ev : ultimas) log("AVL — " + ev); }
            tfAVLNombre.setText("");
            actualizarVistaAVL();
        });

        btnEliminarAVL.addActionListener(e -> {
            String nom = tfAVLEliminar.getText().trim();
            if (nom.isEmpty()) { log("ERROR: Ingrese un nombre para eliminar del AVL de prueba."); return; }
            inventario.avl.eliminar(nom);
            List<ArbolAVL.EventoRotacion> ultimas = inventario.avl.getUltimaOperacion();
            if (ultimas.isEmpty()) log("AVL — Eliminado '"+nom+"' sin necesidad de rotación.");
            else { for (ArbolAVL.EventoRotacion ev : ultimas) log("AVL — " + ev); }
            tfAVLEliminar.setText("");
            actualizarVistaAVL();
        });

        btnPre.addActionListener(e -> {
            List<Producto> r = inventario.avl.preOrden();
            taRecorridosAVL.setText("PREORDEN (Raíz, Izquierda, Derecha):\n" + nombres(r));
            log("AVL — Recorrido PREORDEN calculado (" + r.size() + "productos).");
        });
        btnIn.addActionListener(e -> {
            List<Producto> r = inventario.avl.inOrden();
            taRecorridosAVL.setText("INORDEN (Izquierda, Raíz, Derecha) — orden alfabético:\n" + nombres(r));
            log("AVL — Recorrido INORDEN calculado: productos ordenados alfabéticamente.");
        });
        btnPost.addActionListener(e -> {
            List<Producto> r = inventario.avl.postOrden();
            taRecorridosAVL.setText("POSTORDEN (Izquierda, Derecha, Raíz):\n" + nombres(r));
            log("AVL — Recorrido POSTORDEN calculado (" + r.size() + "productos).");
        });
        btnComparar.addActionListener(e -> {
            inventario.reconstruirABB();
            int hABB = inventario.abb.altura();
            int hAVL = inventario.avl.altura();
            lblComparacionAlturas.setText("Altura ABB (sin balanceo): " + hABB + "   |   Altura AVL (balanceado): " + hAVL
                    + "   →   " + (hAVL <= hABB ? "el AVL es igual o más bajo " : "revisar datos"));
            log("Comparación de alturas — ABB: " + hABB + " | AVL: " + hAVL + " (mismo conjunto de " + inventario.avl.tamanio() + "productos).");
        });

        return p;
    }

    private java.util.Set<Object> nodosDelCamino(ArbolBinarioBusqueda.NodoABB n, String nombre) {
        java.util.Set<Object> out = new java.util.HashSet<>();
        while (n != null) {
            out.add(n);
            int c = nombre.compareToIgnoreCase(n.valor.nombre);
            if (c == 0) break;
            n = (c < 0) ? n.izq : n.der;
        }
        return out;
    }

    private String nombres(List<Producto> productos) {
        List<String> noms = new ArrayList<>();
        for (Producto p : productos) noms.add(p.nombre);
        return String.join(" → ", noms);
    }

    private void actualizarVistaArbolBinario() {
        if (panelDibujoBinario == null) return;
        panelDibujoBinario.setProveedor(new PanelDibujoArbol.ProveedorArbol() {
            public Object getRaizGenerica() { return inventario.arbolBinarioDemo.getRaiz(); }
            public Object getIzq(Object nodo) { return ((ArbolBinario.Nodo<?>) nodo).izq; }
            public Object getDer(Object nodo) { return ((ArbolBinario.Nodo<?>) nodo).der; }
            public String getTexto(Object nodo) { return String.valueOf(((ArbolBinario.Nodo<?>) nodo).valor); }
        });
        panelDibujoBinario.revalidate();
        panelDibujoBinario.repaint();
    }

    private void actualizarVistaABB() {
        if (panelDibujoABB == null) return;
        panelDibujoABB.setProveedor(new PanelDibujoArbol.ProveedorArbol() {
            public Object getRaizGenerica() { return inventario.abb.getRaiz(); }
            public Object getIzq(Object nodo) { return ((ArbolBinarioBusqueda.NodoABB) nodo).izq; }
            public Object getDer(Object nodo) { return ((ArbolBinarioBusqueda.NodoABB) nodo).der; }
            public String getTexto(Object nodo) { return ((ArbolBinarioBusqueda.NodoABB) nodo).valor.nombre; }
        });
        if (lblAlturaABB != null) {
            lblAlturaABB.setText("Tamaño: " + inventario.abb.tamanio() + "productos   |   Altura actual: " + inventario.abb.altura());
        }
        panelDibujoABB.revalidate();
        panelDibujoABB.repaint();
    }

    private void actualizarVistaAVL() {
        if (panelDibujoAVL == null) return;
        panelDibujoAVL.setProveedor(new PanelDibujoArbol.ProveedorArbol() {
            public Object getRaizGenerica() { return inventario.avl.getRaiz(); }
            public Object getIzq(Object nodo) { return ((ArbolAVL.NodoAVL) nodo).izq; }
            public Object getDer(Object nodo) { return ((ArbolAVL.NodoAVL) nodo).der; }
            public String getTexto(Object nodo) { return ((ArbolAVL.NodoAVL) nodo).valor.nombre; }
        });
        if (taBitacoraAVL != null) {
            List<ArbolAVL.EventoRotacion> bitacora = inventario.avl.getBitacoraRotaciones();
            if (bitacora.isEmpty()) {
                taBitacoraAVL.setText("(Sin rotaciones registradas todavía. Inserta o elimina nombres que generen desbalance,\n" +
                        "por ejemplo varios nombres en orden alfabético consecutivo, para forzar una rotación.)");
            } else {
                StringBuilder sb = new StringBuilder();
                int n = 1;
                for (ArbolAVL.EventoRotacion ev : bitacora) sb.append(n++).append(". ").append(ev).append("\n");
                taBitacoraAVL.setText(sb.toString());
                taBitacoraAVL.setCaretPosition(taBitacoraAVL.getDocument().getLength());
            }
        }
        panelDibujoAVL.revalidate();
        panelDibujoAVL.repaint();
    }

    private JPanel buildPanelComparar() {
        JPanel p=new JPanel(new BorderLayout(8,8)); p.setBackground(C_BG); p.setBorder(new EmptyBorder(10,10,10,10));
        JLabel hdr=new JLabel("Comparador de productos (hasta 3)"); hdr.setFont(new Font("Segoe UI",Font.BOLD,14)); hdr.setForeground(C_PURPLE);
        p.add(hdr,BorderLayout.NORTH);
        cbCmp1=styledSelectCombo(); cbCmp2=styledSelectCombo(); cbCmp3=styledSelectCombo();
        JPanel top=new JPanel(new GridLayout(3,2,6,6)); top.setBackground(C_BG);
        top.add(fieldLabel("Producto 1:")); top.add(cbCmp1);
        top.add(fieldLabel("Producto 2:")); top.add(cbCmp2);
        top.add(fieldLabel("Producto 3:")); top.add(cbCmp3);
        p.add(top,BorderLayout.NORTH);
        tablaCmp=new JTable(new DefaultTableModel(new String[]{"Criterio","Producto 1","Producto 2","Producto 3"},0){public boolean isCellEditable(int r,int c){return false;}}){
            public Component prepareRenderer(TableCellRenderer r,int row,int col){
                Component c=super.prepareRenderer(r,row,col); if(!isRowSelected(row))c.setBackground(row%2==0?Color.WHITE:C_ROW_ALT); return c;
            }
        };
        tablaCmp.setFont(F_LABEL); tablaCmp.setRowHeight(26); tablaCmp.setShowGrid(false);
        estilizarHeader(tablaCmp, C_PURPLE, Color.WHITE); tablaCmp.getTableHeader().setFont(F_BOLD);
        JScrollPane sc=new JScrollPane(tablaCmp); sc.setBorder(BorderFactory.createLineBorder(new Color(200,180,220)));
        p.add(sc,BorderLayout.CENTER);
        JButton btn=primaryBtn("Comparar",C_PURPLE); p.add(btn,BorderLayout.SOUTH);
        btn.addActionListener(e->{
            ComparadorProductos cmp=new ComparadorProductos();
            for(JComboBox<String> cb:new JComboBox[]{cbCmp1,cbCmp2,cbCmp3}){
                String nom=comboTexto(cb); if(nom.isEmpty())continue;
                Producto prod=inventario.buscar(nom); if(prod==null){log("No encontrado: "+nom);return;} cmp.agregar(prod);
            }
            String[][] tabla=cmp.generarTablaComparacion();
            DefaultTableModel m=(DefaultTableModel)tablaCmp.getModel(); m.setRowCount(0);
            for(String[] fila:tabla)m.addRow(fila);
        });
        return p;
    }

    private JScrollPane buildPanelOrdenar() {
        JPanel card=cardPanel("Ordenar",new Color(60,80,120));
        JLabel header=new JLabel("Algoritmos de ordenamiento");
        header.setFont(new Font("Segoe UI",Font.BOLD,15)); header.setForeground(new Color(60,80,120));
        card.add(header,gbc(0,0,2,1)); card.add(new JSeparator(),gbc(0,1,2,1));

        comboCriterio=styledCombo(new String[]{"nombre","precio_asc","precio_desc","stock_asc","stock_desc","categoria"});
        card.add(fieldLabel("Criterio de ordenamiento:"),gbc(0,2,1,0)); card.add(comboCriterio,gbc(1,2,1,1));

        JButton btnMerge=primaryBtn("MergeSort O(n log n) — estable",C_ACCENT); card.add(btnMerge,gbc(0,3,2,1));
        JButton btnQuick=primaryBtn("QuickSort O(n log n) promedio",new Color(39,130,100)); card.add(btnQuick,gbc(0,4,2,1));

        btnMerge.addActionListener(e->{
            List<Producto> lista=inventario.lista.aLista();
            Ordenamiento.mergeSort(lista,Ordenamiento.porCriterios((String)comboCriterio.getSelectedItem()));
            reordenarListaDoble(lista); refrescarTabla(); log("MergeSort aplicado — criterio: "+comboCriterio.getSelectedItem());
        });
        btnQuick.addActionListener(e->{
            List<Producto> lista=inventario.lista.aLista();
            Ordenamiento.quickSort(lista,Ordenamiento.porCriterios((String)comboCriterio.getSelectedItem()));
            reordenarListaDoble(lista); refrescarTabla(); log("QuickSort aplicado — criterio: "+comboCriterio.getSelectedItem());
        });

        card.add(new JSeparator(),gbc(0,5,2,1));
        JLabel lblBin=new JLabel("Búsqueda Binaria O(log n) + corrección Levenshtein — requiere orden por nombre:"); lblBin.setFont(F_BOLD); lblBin.setForeground(new Color(60,80,120));
        card.add(lblBin,gbc(0,6,2,1));
        JButton btnBin=primaryBtn("Búsqueda binaria",new Color(80,60,140)); card.add(btnBin,gbc(0,7,2,1));
        btnBin.addActionListener(e->{
            String nom=JOptionPane.showInputDialog(this,"Nombre a buscar (lista debe estar ordenada por nombre):","Búsqueda Binaria",JOptionPane.PLAIN_MESSAGE);
            if(nom==null||nom.isEmpty())return;
            List<Producto> lista=inventario.lista.aLista();
            Busqueda.ResultadoBinariaCorregida res=Busqueda.binariaPorNombreConCorreccion(lista,nom,3);
            if(res.encontradoExacto){
                Producto p=res.exacto;
                log("Búsqueda binaria: encontrado en "+res.comparaciones+" comparación(es) → "+p.nombre+" | "+p.categoria+" | S/"+String.format("%.2f",p.precioUnitario));
            } else if(!res.sugerencias.isEmpty()){
                log("Búsqueda binaria: sin coincidencia exacta para \""+nom+"\" ("+res.comparaciones+" comparaciones). ¿Quisiste decir? (Levenshtein):");
                res.sugerencias.forEach(x->log("    → "+x.nombre+" | "+x.categoria+" | S/"+String.format("%.2f",x.precioUnitario)));
            } else {
                log("Búsqueda binaria: no encontrado, ni siquiera con corrección Levenshtein — "+nom);
            }
        });

        JPanel wrap=new JPanel(new BorderLayout()); wrap.setBackground(C_BG);
        wrap.add(card,BorderLayout.NORTH); return wrapScroll(wrap);
    }

    private JPanel buildPanelProveedores() {
        JPanel p=new JPanel(new BorderLayout(8,8)); p.setBackground(C_BG); p.setBorder(new EmptyBorder(10,10,10,10));
        JLabel hdr=new JLabel("Catálogo de Proveedores (Arreglo fijo, cap. "+estructuras.CatalogoProveedores.CAPACIDAD+" — CRUD completo)");
        hdr.setFont(new Font("Segoe UI",Font.BOLD,14)); hdr.setForeground(new Color(0,110,140));
        p.add(hdr,BorderLayout.NORTH);

        tablaProveedores=new JTable(new DefaultTableModel(new String[]{"Código","Nombre","Categoría","Teléfono","Calificación"},0){
            public boolean isCellEditable(int r,int c){return false;}
        }){
            public Component prepareRenderer(TableCellRenderer r,int row,int col){
                Component c=super.prepareRenderer(r,row,col); if(!isRowSelected(row))c.setBackground(row%2==0?Color.WHITE:C_ROW_ALT); return c;
            }
        };
        tablaProveedores.setFont(F_LABEL); tablaProveedores.setRowHeight(26); tablaProveedores.setShowGrid(false);
        estilizarHeader(tablaProveedores, new Color(0,110,140), Color.WHITE); tablaProveedores.getTableHeader().setFont(F_BOLD);
        JScrollPane sc=new JScrollPane(tablaProveedores); sc.setBorder(BorderFactory.createLineBorder(new Color(150,200,210)));
        p.add(sc,BorderLayout.CENTER);

        JPanel form=new JPanel(new GridBagLayout()); form.setBackground(C_BG);
        cbProvCodigo=styledSelectCombo(); cbProvCodigo.setEditable(true);
        tfProvNombre=styledField(16); tfProvTelefono=styledField(10); tfProvCalificacion=styledField(6);
        cbProvCategoria=styledCombo(CATEGORIAS);
        form.add(fieldLabel("Código (elija uno existente o escriba uno nuevo):"),gbc(0,0,1,0));      form.add(cbProvCodigo,gbc(1,0,1,1));
        form.add(fieldLabel("Nombre:"),gbc(2,0,1,0));      form.add(tfProvNombre,gbc(3,0,1,1));
        form.add(fieldLabel("Categoría:"),gbc(0,1,1,0));   form.add(cbProvCategoria,gbc(1,1,1,1));
        form.add(fieldLabel("Teléfono:"),gbc(2,1,1,0));    form.add(tfProvTelefono,gbc(3,1,1,1));
        form.add(fieldLabel("Calificación (0-5):"),gbc(0,2,1,0)); form.add(tfProvCalificacion,gbc(1,2,1,1));

        JPanel botones=new JPanel(new FlowLayout(FlowLayout.LEFT,6,4)); botones.setBackground(C_BG);
        JButton btnAdd=primaryBtn("Registrar",C_GREEN);
        JButton btnAct=primaryBtn("Actualizar (tel./calif.)",C_ACCENT);
        JButton btnDel=primaryBtn("Eliminar",C_RED);
        JButton btnBuscar=primaryBtn("Leer por código",new Color(0,110,140));
        botones.add(btnAdd); botones.add(btnAct); botones.add(btnDel); botones.add(btnBuscar);

        JPanel south=new JPanel(new BorderLayout()); south.setBackground(C_BG);
        south.add(form,BorderLayout.NORTH); south.add(botones,BorderLayout.SOUTH);
        p.add(south,BorderLayout.SOUTH);

        btnAdd.addActionListener(e->{
            String cod=comboTexto(cbProvCodigo), nom=tfProvNombre.getText().trim(), tel=tfProvTelefono.getText().trim();
            if(cod.isEmpty()||nom.isEmpty()){log("ERROR: Código y nombre son obligatorios.");return;}
            double calif; try{ calif = tfProvCalificacion.getText().trim().isEmpty()?0:Double.parseDouble(tfProvCalificacion.getText().trim()); }
            catch(NumberFormatException ex){log("ERROR: Calificación debe ser numérica.");return;}
            String cat=(String)cbProvCategoria.getSelectedItem();
            log(inventario.agregarProveedor(new Proveedor(cod,nom,cat,tel,calif)));
            refrescarTablaProveedores();
        });
        btnAct.addActionListener(e->{
            String cod=comboTexto(cbProvCodigo);
            if(cod.isEmpty()){log("ERROR: Seleccione el código del proveedor a actualizar.");return;}
            double calif; try{ calif = tfProvCalificacion.getText().trim().isEmpty()?0:Double.parseDouble(tfProvCalificacion.getText().trim()); }
            catch(NumberFormatException ex){log("ERROR: Calificación debe ser numérica.");return;}
            log(inventario.actualizarProveedor(cod,tfProvTelefono.getText().trim(),calif));
            refrescarTablaProveedores();
        });
        btnDel.addActionListener(e->{
            String cod=comboTexto(cbProvCodigo);
            if(cod.isEmpty()){log("ERROR: Seleccione el código del proveedor a eliminar.");return;}
            log(inventario.eliminarProveedor(cod));
            refrescarTablaProveedores();
        });
        btnBuscar.addActionListener(e->{
            String cod=comboTexto(cbProvCodigo);
            Proveedor pr=inventario.leerProveedor(cod);
            if(pr==null){log("No se encontró proveedor con código: "+cod);return;}
            tfProvNombre.setText(pr.nombre); tfProvTelefono.setText(pr.telefono); tfProvCalificacion.setText(String.valueOf(pr.calificacion));
            cbProvCategoria.setSelectedItem(pr.categoria);
            log("Proveedor encontrado: "+pr.nombre);
        });
        return p;
    }

    private JPanel buildPanelPedidos() {
        JPanel p=new JPanel(new BorderLayout(8,8)); p.setBackground(C_BG); p.setBorder(new EmptyBorder(10,10,10,10));
        JLabel hdr=new JLabel("Pedidos de Reposición pendientes (Lista Enlazada Simple)");
        hdr.setFont(new Font("Segoe UI",Font.BOLD,14)); hdr.setForeground(new Color(120,80,40));
        p.add(hdr,BorderLayout.NORTH);

        tablaPedidos=new JTable(new DefaultTableModel(new String[]{"ID","Producto","Proveedor","Cantidad","Prioridad"},0){
            public boolean isCellEditable(int r,int c){return false;}
        }){
            public Component prepareRenderer(TableCellRenderer r,int row,int col){
                Component c=super.prepareRenderer(r,row,col); if(!isRowSelected(row))c.setBackground(row%2==0?Color.WHITE:C_ROW_ALT); return c;
            }
        };
        tablaPedidos.setFont(F_LABEL); tablaPedidos.setRowHeight(26); tablaPedidos.setShowGrid(false);
        estilizarHeader(tablaPedidos, new Color(120,80,40), Color.WHITE); tablaPedidos.getTableHeader().setFont(F_BOLD);
        JScrollPane sc=new JScrollPane(tablaPedidos); sc.setBorder(BorderFactory.createLineBorder(new Color(210,180,150)));
        p.add(sc,BorderLayout.CENTER);

        JPanel form=new JPanel(new GridBagLayout()); form.setBackground(C_BG);
        cbPedProducto=styledSelectCombo(); cbPedProveedor=styledSelectCombo(); tfPedCantidad=styledField(6); cbPedId=styledSelectCombo();
        cbPedPrioridad=styledCombo(new String[]{"1 - Urgente","2","3","4","5 - Baja"});
        form.add(fieldLabel("Producto:"),gbc(0,0,1,0));   form.add(cbPedProducto,gbc(1,0,1,1));
        form.add(fieldLabel("Proveedor:"),gbc(2,0,1,0)); form.add(cbPedProveedor,gbc(3,0,1,1));
        form.add(fieldLabel("Cantidad:"),gbc(0,1,1,0));   form.add(tfPedCantidad,gbc(1,1,1,1));
        form.add(fieldLabel("Prioridad:"),gbc(2,1,1,0));  form.add(cbPedPrioridad,gbc(3,1,1,1));
        form.add(fieldLabel("ID pedido (buscar/recibir):"),gbc(0,2,1,0)); form.add(cbPedId,gbc(1,2,1,1));

        JPanel botones=new JPanel(new FlowLayout(FlowLayout.LEFT,6,4)); botones.setBackground(C_BG);
        JButton btnGenerar=primaryBtn("Generar pedido",C_GREEN);
        JButton btnBuscar=primaryBtn("Buscar por ID",new Color(120,80,40));
        JButton btnRecibir=primaryBtn("Recibir (elimina)",C_ACCENT);
        JButton btnOrdenar=primaryBtn("Ordenar por prioridad",new Color(80,60,140));
        botones.add(btnGenerar); botones.add(btnBuscar); botones.add(btnRecibir); botones.add(btnOrdenar);

        JPanel south=new JPanel(new BorderLayout()); south.setBackground(C_BG);
        south.add(form,BorderLayout.NORTH); south.add(botones,BorderLayout.SOUTH);
        p.add(south,BorderLayout.SOUTH);

        btnGenerar.addActionListener(e->{
            try{
                String prod=comboTexto(cbPedProducto), prov=comboTexto(cbPedProveedor);
                if(prod.isEmpty()||prov.isEmpty()){log("ERROR: Seleccione producto y proveedor.");return;}
                int cant=Integer.parseInt(tfPedCantidad.getText().trim());
                int prio=cbPedPrioridad.getSelectedIndex()+1;
                log(inventario.generarPedido(prod,prov,cant,prio));
                refrescarTablaPedidos();
            }catch(NumberFormatException ex){log("ERROR: Cantidad debe ser numérica.");}
        });
        btnBuscar.addActionListener(e->{
            try{
                String idSel=comboTexto(cbPedId); if(idSel.isEmpty()){log("ERROR: Seleccione un ID de pedido.");return;}
                int id=Integer.parseInt(idSel);
                PedidoReposicion ped=inventario.buscarPedido(id);
                if(ped==null)log("No se encontró el pedido #"+id);
                else log("Encontrado (lista simple, recorrido por punteros): "+ped);
            }catch(NumberFormatException ex){log("ERROR: Ingrese un ID numérico.");}
        });
        btnRecibir.addActionListener(e->{
            try{
                String idSel=comboTexto(cbPedId); if(idSel.isEmpty()){log("ERROR: Seleccione un ID de pedido.");return;}
                int id=Integer.parseInt(idSel);
                log(inventario.recibirPedido(id));
                refrescarTablaPedidos(); refrescarTabla(); actualizarEstadisticas();
            }catch(NumberFormatException ex){log("ERROR: Ingrese un ID numérico.");}
        });
        btnOrdenar.addActionListener(e->{
            inventario.ordenarPedidosPorPrioridad();
            refrescarTablaPedidos();
            log("Pedidos reordenados por prioridad (reenlazado de nodos, Bubble Sort sobre punteros).");
        });
        return p;
    }

    private JPanel buildPanelAlertas() {
        JPanel p=new JPanel(new BorderLayout(8,8)); p.setBackground(C_BG); p.setBorder(new EmptyBorder(10,10,10,10));
        JLabel hdr=new JLabel("Alertas de stock bajo (Cola con Prioridad — heap binario)");
        hdr.setFont(new Font("Segoe UI",Font.BOLD,14)); hdr.setForeground(C_RED);

        tablaAlertas=new JTable(new DefaultTableModel(new String[]{"Prioridad","Producto","Categoría","Stock actual","Umbral"},0){
            public boolean isCellEditable(int r,int c){return false;}
        }){
            public Component prepareRenderer(TableCellRenderer r,int row,int col){
                Component c=super.prepareRenderer(r,row,col); if(!isRowSelected(row))c.setBackground(row%2==0?Color.WHITE:C_ROW_ALT); return c;
            }
        };
        tablaAlertas.setFont(F_LABEL); tablaAlertas.setRowHeight(26); tablaAlertas.setShowGrid(false);
        estilizarHeader(tablaAlertas, C_RED, Color.WHITE); tablaAlertas.getTableHeader().setFont(F_BOLD);
        JScrollPane sc=new JScrollPane(tablaAlertas); sc.setBorder(BorderFactory.createLineBorder(new Color(230,180,180)));

        JLabel info=new JLabel("La fila #1 es la más urgente (menor stock) — así lo determina el heap, no el orden de inserción.");
        info.setFont(F_SMALL); info.setForeground(new Color(120,40,40)); info.setBorder(new EmptyBorder(0,4,6,0));
        JPanel north=new JPanel(new BorderLayout()); north.setBackground(C_BG);
        north.add(hdr,BorderLayout.NORTH); north.add(info,BorderLayout.SOUTH);
        p.add(north,BorderLayout.NORTH); p.add(sc,BorderLayout.CENTER);

        JPanel botones=new JPanel(new FlowLayout(FlowLayout.LEFT,6,4)); botones.setBackground(C_BG);
        JButton btnVer=primaryBtn("Ver más urgente (peek)",new Color(160,40,40));
        JButton btnAtender=primaryBtn("Atender más urgente (poll + pedido auto.)",C_RED);
        JButton btnRefrescar=primaryBtn("Refrescar",new Color(100,100,100));
        botones.add(btnVer); botones.add(btnAtender); botones.add(btnRefrescar);
        p.add(botones,BorderLayout.SOUTH);

        btnVer.addActionListener(e->{
            Producto top=inventario.verAlertaMasUrgente();
            if(top==null)log("Heap de alertas vacío — no hay productos en stock bajo.");
            else log("Tope del heap (peek): "+top.nombre+" | stock="+top.cantidad+" | categoría="+top.categoria);
        });
        btnAtender.addActionListener(e->{
            log(inventario.atenderAlertaMasUrgente());
            refrescarTablaAlertas(); refrescarTablaPedidos(); actualizarEstadisticas();
        });
        btnRefrescar.addActionListener(e->refrescarTablaAlertas());

        return p;
    }

  
    private void accionAgregar() {
        try {
            String nom=tfNombre.getText().trim(); String cat=(String)cbCategoria.getSelectedItem(); String plat=(String)cbPlataforma.getSelectedItem();
            int cant=Integer.parseInt(tfCantidad.getText().trim()); double pre=Double.parseDouble(tfPrecio.getText().trim());
            if(nom.isEmpty()){log("ERROR: El nombre es obligatorio.");return;}
            log(inventario.agregar(new Producto(nom,cat,plat,cant,pre)));
            tfNombre.setText(""); tfCantidad.setText(""); tfPrecio.setText("");
            refrescarTabla(); actualizarArbolCategorias(); actualizarEstadisticas();
            inventario.reconstruirArbolBinarioDemo();
            actualizarVistaArbolBinario(); actualizarVistaABB(); actualizarVistaAVL();
        } catch(NumberFormatException ex){log("ERROR: Cantidad y precio deben ser números.");}
    }


    private void refrescarTabla() {
        DefaultTableModel m=(DefaultTableModel)tablaInventario.getModel(); m.setRowCount(0);
        for(Producto p:inventario.listar())
            m.addRow(new Object[]{p.nombre,p.categoria,p.plataforma,p.cantidad,String.format("S/%.2f",p.precioUnitario),String.format("S/%.2f",p.valorTotal())});
        actualizarCombosProductos();
    }

    private void actualizarRanking() {
        if (tablaRanking==null || comboCategoriaRanking==null) return;

        ActionListener[] listeners = comboCategoriaRanking.getActionListeners();
        for (ActionListener al : listeners) comboCategoriaRanking.removeActionListener(al);
        String seleccionPrevia = (String) comboCategoriaRanking.getSelectedItem();
        comboCategoriaRanking.removeAllItems();
        comboCategoriaRanking.addItem("Todas las categorías (Top 5 c/u)");
        for (String cat : inventario.ranking.getCategoriasRankeables()) comboCategoriaRanking.addItem(cat);
        boolean encontrada=false;
        if (seleccionPrevia!=null) {
            for (int i=0;i<comboCategoriaRanking.getItemCount();i++) {
                if (comboCategoriaRanking.getItemAt(i).equals(seleccionPrevia)) {
                    comboCategoriaRanking.setSelectedIndex(i); encontrada=true; break;
                }
            }
        }
        if (!encontrada) comboCategoriaRanking.setSelectedIndex(0);
        for (ActionListener al : listeners) comboCategoriaRanking.addActionListener(al);

        DefaultTableModel m=(DefaultTableModel)tablaRanking.getModel(); m.setRowCount(0);
        String seleccion = (String) comboCategoriaRanking.getSelectedItem();

        if (seleccion==null || seleccion.startsWith("Todas")) {
            Map<String, List<Producto>> porCategoria = inventario.ranking.getTopPorTodasLasCategorias(5);
            for (Map.Entry<String, List<Producto>> entry : porCategoria.entrySet()) {
                int pos=1;
                for (Producto p : entry.getValue()) {
                    m.addRow(new Object[]{pos, entry.getKey(), p.nombre, p.plataforma, p.totalVendido(), String.format("S/%.2f",p.precioUnitario)});
                    pos++;
                }
            }
        } else {
            List<Producto> top = inventario.ranking.getTopPorCategoria(seleccion, 20);
            int pos=1;
            for (Producto p : top) {
                m.addRow(new Object[]{pos, p.categoria, p.nombre, p.plataforma, p.totalVendido(), String.format("S/%.2f",p.precioUnitario)});
                pos++;
            }
        }
    }

    private void actualizarHistorial() {
        if(modeloHistorial==null)return;
        modeloHistorial.clear();
        for(String s:inventario.historial.obtenerTodas()) modeloHistorial.addElement(s);
    }

    private void refrescarTablaProveedores() {
        if(tablaProveedores==null)return;
        DefaultTableModel m=(DefaultTableModel)tablaProveedores.getModel(); m.setRowCount(0);
        for(Proveedor pr:inventario.listarProveedores())
            m.addRow(new Object[]{pr.codigo,pr.nombre,pr.categoria,pr.telefono,String.format("%.1f",pr.calificacion)});
        actualizarCombosProveedores();
    }

    private void refrescarTablaPedidos() {
        if(tablaPedidos==null)return;
        DefaultTableModel m=(DefaultTableModel)tablaPedidos.getModel(); m.setRowCount(0);
        for(PedidoReposicion ped:inventario.listarPedidos())
            m.addRow(new Object[]{ped.idPedido,ped.productoNombre,ped.proveedorCodigo,ped.cantidadSolicitada,ped.prioridad});
        actualizarCombosPedidos();
    }

    private void refrescarTablaColaVentas() {
        if(tablaColaVentas==null)return;
        DefaultTableModel m=(DefaultTableModel)tablaColaVentas.getModel(); m.setRowCount(0);
        List<VentaPendiente> cola=inventario.listarColaVentas();
        for(VentaPendiente v:cola)
            m.addRow(new Object[]{"#"+v.turno,v.producto.nombre,v.cantidad,v.etiquetaPrioridad()});
        if(lblColaVentasInfo!=null){
            int u=inventario.colaVentas.tamanioPorNivel(1), n=inventario.colaVentas.tamanioPorNivel(2), p=inventario.colaVentas.tamanioPorNivel(3);
            lblColaVentasInfo.setText(cola.size()+" turno(s) en espera  —  Urgente: "+u+"  |  Normal: "+n+"  |  Programada: "+p);
        }
    }

    private void refrescarTablaAlertas() {
        if(tablaAlertas==null)return;
        DefaultTableModel m=(DefaultTableModel)tablaAlertas.getModel(); m.setRowCount(0);
        List<Producto> ordenadas=inventario.alertasStockBajo();
        for(int i=0;i<ordenadas.size();i++){
            Producto p=ordenadas.get(i);
            m.addRow(new Object[]{i+1,p.nombre,p.categoria,p.cantidad,inventario.umbralAlerta});
        }
    }

    private void actualizarArbolCategorias() {
        DefaultMutableTreeNode raiz=new DefaultMutableTreeNode("Inventario");
        Map<String,DefaultMutableTreeNode> map=new LinkedHashMap<>();
        for(Producto p:inventario.listar())
            map.computeIfAbsent(p.categoria,k->{DefaultMutableTreeNode n=new DefaultMutableTreeNode(" "+k);raiz.add(n);return n;})
               .add(new DefaultMutableTreeNode(" "+p.nombre+" ["+p.plataforma+"] S/"+String.format("%.2f",p.precioUnitario)));
        arbolCat.setModel(new DefaultTreeModel(raiz));
        for(int i=0;i<arbolCat.getRowCount();i++) arbolCat.expandRow(i);
    }

    private void actualizarEstadisticas() {
        List<Producto> lista=inventario.listar();
        int total=lista.size();
        double valor=lista.stream().mapToDouble(p->p.valorTotal()).sum();
        long alertas=lista.stream().filter(p->p.cantidad<=inventario.umbralAlerta).count();
        lblProductos.setText("  "+total+"productos  ");
        lblTotal.setText(String.format("S/ %,.2f total  ",valor));
        lblAlertas.setText("  "+alertas+"en alerta (≤"+inventario.umbralAlerta+")  ");
        lblAlertas.setBackground(alertas>0?C_RED:C_GREEN);
        refrescarTablaAlertas();
        refrescarTablaColaVentas();
    }

    private void reordenarListaDoble(List<Producto> lista) {
        List<String> noms=new ArrayList<>();
        for(Producto p:inventario.lista.aLista()) noms.add(p.nombre);
        for(String nom:noms) inventario.lista.eliminar(nom);
        for(Producto p:lista) inventario.lista.insertar(p);
    }

    private void log(String msg) {
        logArea.append("> "+msg+"\n");
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }

    public static void main(String[] args) {
        try{for(UIManager.LookAndFeelInfo i:UIManager.getInstalledLookAndFeels())if("Nimbus".equals(i.getName())){UIManager.setLookAndFeel(i.getClassName());break;}}catch(Exception ignored){}
        SwingUtilities.invokeLater(()->new SistemaDeGestion().setVisible(true));
    }
}
