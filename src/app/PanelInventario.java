package app;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import modelo.InventarioProductos;
import modelo.Producto;
import servicio.Negocio;

//panel de inventario de productos terminados
public class PanelInventario extends JPanel {
    private static final long serialVersionUID = 1L;

    private final Negocio negocio;
    private final DefaultTableModel modelo;
    private final JTable tabla;
    private final javax.swing.JTextField busqueda = new javax.swing.JTextField(12);

    public PanelInventario(Negocio negocio) {
        this.negocio = negocio;
        setLayout(new BorderLayout(10, 10));
        modelo = new DefaultTableModel(new Object[]{"Nombre", "Precio", "Existencias"}, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) { return false; }
        };
        tabla = new JTable(modelo);
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        JPanel consultas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        consultas.add(busqueda);
        JButton buscar = new JButton("Buscar");
        buscar.addActionListener(e -> actualizarTabla());
        busqueda.addActionListener(e -> actualizarTabla());
        consultas.add(buscar);

        JButton estanteria = new JButton("Estantería");
        estanteria.addActionListener(e -> mostrarEstanteria());
        consultas.add(estanteria);
        add(consultas, BorderLayout.NORTH);

        //opciones de sumar y restar
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton modificar = new JButton("Sumar / Restar");
        botones.add(modificar);
        add(botones, BorderLayout.SOUTH);

        modificar.addActionListener(e -> cambiarExistencias());
        actualizarTabla();
    }

    public void actualizarTabla() {
        modelo.setRowCount(0);
        String texto = busqueda.getText();
        Producto[] productos = texto.isBlank() ? negocio.getCatalogo() : negocio.buscarProductos(texto);
        for (Producto p : productos) {
            InventarioProductos inv = negocio.buscarInventario(p);
            modelo.addRow(new Object[]{p.getNombre(), p.getPrecioPesos(), inv.getCantidadExistente()});
        }
    }

    private void mostrarEstanteria() {
        modelo.Estanteria estante = negocio.getEstanteria();
        JPanel cuadricula = new JPanel(new java.awt.GridLayout(estante.getFilas(), estante.getColumnas(), 4, 4));
        for (int fila = 0; fila < estante.getFilas(); fila++) {
            for (int columna = 0; columna < estante.getColumnas(); columna++) {
                final int f = fila;
                final int c = columna;
                Producto producto = estante.consultarPosicion(f, c);
                JButton casilla = new JButton(producto == null ? "Vacío" : producto.getNombre());
                casilla.addActionListener(evento -> {
                    Producto actual = estante.consultarPosicion(f, c);
                    if (actual == null) {
                        String nombre = JOptionPane.showInputDialog(cuadricula, "Nombre del producto a colocar:");
                        if (nombre == null) return;
                        InventarioProductos registro = negocio.buscarProducto(nombre);
                        if (registro == null) mostrarError("Producto desconocido.");
                        else if (estante.colocarProducto(f, c, registro.getProducto())) {
                            casilla.setText(registro.getProducto().getNombre());
                        }
                    } else if (JOptionPane.showConfirmDialog(cuadricula, actual.describir() + "\n¿Retirar de esta posición?",
                            "Estantería", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                        estante.retirarProducto(f, c);
                        casilla.setText("Vacío");
                    }
                });
                cuadricula.add(casilla);
            }
        }
        JOptionPane.showMessageDialog(this, cuadricula, "Estantería", JOptionPane.PLAIN_MESSAGE);
    }

    private void cambiarExistencias() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            mostrarError("Seleccione un producto de la tabla.");
            return;
        }
        String nombre = modelo.getValueAt(fila, 0).toString();
        InventarioProductos registro = negocio.buscarProducto(nombre);
        String[] opciones = {"Sumar", "Restar"};
        int accion = JOptionPane.showOptionDialog(this, "¿Qué desea hacer?", "Existencias",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, opciones, opciones[0]);
        if (accion < 0) return;

        String texto = JOptionPane.showInputDialog(this, "Cantidad:");
        if (texto == null) return;
        try {
            int cantidad = Integer.parseInt(texto.trim());
            if (cantidad <= 0) {
                mostrarError("La cantidad debe ser positiva.");
                return;
            }
            if (accion == 0) {
                //al sumar existencias, se verifica y descuenta la receta en InventarioPrimo
                String errorInsumos = negocio.producirYAgregarInventario(registro, cantidad);
                if (errorInsumos != null) {
                    mostrarError(errorInsumos);
                } else {
                    actualizarTabla();
                }
            } else {
                //restar inventario n0 afecta al Inventario Primo.
                if (registro.restarStock(cantidad)) {
                    actualizarTabla();
                } else {
                    mostrarError("La cantidad no puede superar las existencias actuales.");
                }
            }
        } catch (NumberFormatException ex) {
            mostrarError("La cantidad ingresada no es válida.");
        }
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Atención", JOptionPane.ERROR_MESSAGE);
    }
}