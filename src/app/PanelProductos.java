package app;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import modelo.Producto;
import modelo.InventarioProductos;
import servicio.Negocio;

public class PanelProductos extends JPanel {

    private static final long serialVersionUID = 1L;

    private final Negocio negocio;
    private final DefaultTableModel modelo;
    private final JTable tabla;
    private final javax.swing.JTextField busqueda = new javax.swing.JTextField(12);

    public PanelProductos(Negocio negocio) {
        this.negocio = negocio;
        setLayout(new BorderLayout(10, 10));
        modelo = new DefaultTableModel(new Object[] {"Nombre", "Precio", "Existencias"}, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        tabla = new JTable(modelo);
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        JPanel consultas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        consultas.add(busqueda);
        JButton buscar = new JButton("Buscar");
        buscar.addActionListener(evento -> actualizarTabla());
        busqueda.addActionListener(evento -> actualizarTabla());
        consultas.add(buscar);
        JButton estanteria = new JButton("Estantería");
        estanteria.addActionListener(evento -> mostrarEstanteria());
        consultas.add(estanteria);
        JButton detalle = new JButton("Detalle");
        detalle.addActionListener(evento -> {
            int fila = tabla.getSelectedRow();
            if (fila < 0) mostrarError("Seleccione un producto.");
            else JOptionPane.showMessageDialog(this, negocio.buscarProducto(modelo.getValueAt(fila, 0).toString()).getProducto().describir());
        });
        consultas.add(detalle);
        add(consultas, BorderLayout.NORTH);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton anadir = new JButton("Añadir");
        JButton eliminar = new JButton("Eliminar");
        JButton modificar = new JButton("Sumar / Restar");
        botones.add(anadir);
        botones.add(eliminar);
        botones.add(modificar);
        add(botones, BorderLayout.SOUTH);

        anadir.addActionListener(evento -> anadirProducto());
        eliminar.addActionListener(evento -> eliminarProducto());
        modificar.addActionListener(evento -> cambiarExistencias());
        actualizarTabla();
    }

    public void actualizarTabla() {
        modelo.setRowCount(0);
        String texto = busqueda.getText();
        // Si la búsqueda está vacía, mostramos todo el catálogo. Si hay texto, buscamos por parte del nombre.
        Producto[] productos = texto.isBlank() ? negocio.getCatalogo() : negocio.buscarProductos(texto);
        for (Producto producto : productos) {
            InventarioProductos inventario = negocio.buscarInventario(producto);
            // Cada producto calcula su precio según su clase. Las existencias se consultan en el inventario.
            modelo.addRow(new Object[] {
                producto.getNombre(), producto.getPrecioPesos(), inventario.getCantidadExistente()
            });
        }
    }

    private void mostrarEstanteria() {
        modelo.Estanteria estante = negocio.getEstanteria();
        JPanel cuadricula = new JPanel(new java.awt.GridLayout(estante.getFilas(), estante.getColumnas(), 4, 4));
        for (int fila = 0; fila < estante.getFilas(); fila++) {
            for (int columna = 0; columna < estante.getColumnas(); columna++) {
                // Guardamos la fila y la columna para que cada botón consulte su propia posición en la matriz.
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
                        if (registro == null) {
                            mostrarError("Producto desconocido.");
                        } else if (estante.colocarProducto(f, c, registro.getProducto())) {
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

    private void anadirProducto() {
        try {
            String nombre = JOptionPane.showInputDialog(this, "Nombre del producto:");
            if (nombre == null) return;
            String precioTexto = JOptionPane.showInputDialog(this, "Precio en pesos:");
            if (precioTexto == null) return;
            long precio = Long.parseLong(precioTexto.trim());
            String codigo = JOptionPane.showInputDialog(this, "Código:");
            if (codigo == null) return;
            String descripcion = JOptionPane.showInputDialog(this, "Descripción:");
            if (descripcion == null) return;
            String[] tipos = {"Regular", "De temporada", "Personalizado"};
            int tipo = JOptionPane.showOptionDialog(this, "Tipo de producto:", "Añadir producto",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, tipos, tipos[0]);
            if (tipo < 0) return;
            Producto producto;
            if (tipo == 0) {
                producto = new modelo.ProductoRegular(nombre, codigo, precio, descripcion, false);
            } else if (tipo == 1) {
                String epoca = JOptionPane.showInputDialog(this, "Época festiva:");
                if (epoca == null) return;
                String descuento = JOptionPane.showInputDialog(this, "Descuento en pesos:");
                if (descuento == null) return;
                producto = new modelo.ProductoTemporada(nombre, codigo, precio, descripcion, epoca,
                        Long.parseLong(descuento.trim()));
            } else {
                String especificaciones = JOptionPane.showInputDialog(this, "Especificaciones:");
                if (especificaciones == null) return;
                String recargo = JOptionPane.showInputDialog(this, "Recargo en pesos:");
                if (recargo == null) return;
                producto = new modelo.ProductoPersonalizado(nombre, codigo, precio, descripcion, false,
                        especificaciones, Long.parseLong(recargo.trim()));
            }
            String cantidadTexto = JOptionPane.showInputDialog(this, "Existencias iniciales:");
            if (cantidadTexto == null) return;
            int cantidad = Integer.parseInt(cantidadTexto.trim());
            if (!negocio.registrarProducto(producto, cantidad)) {
                mostrarError("No se pudo registrar. Revise el nombre, las existencias y el espacio disponible.");
                return;
            }
            actualizarTabla();
        } catch (IllegalArgumentException | ArithmeticException error) {
            mostrarError("Revise que los valores numéricos sean válidos y no negativos.");
        }
    }

    private void eliminarProducto() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            mostrarError("Seleccione un producto de la tabla.");
            return;
        }
        String nombre = modelo.getValueAt(fila, 0).toString();
        if (negocio.eliminarProducto(nombre)) actualizarTabla();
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
            boolean correcto;
            if (accion == 0) correcto = registro.agregarStock(cantidad);
            else correcto = registro.restarStock(cantidad);
            if (correcto) actualizarTabla();
            else mostrarError("La cantidad debe ser positiva y no superar las existencias.");
        } catch (NumberFormatException | ArithmeticException error) {
            mostrarError("La cantidad ingresada no es válida.");
        }
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Atención", JOptionPane.ERROR_MESSAGE);
    }
}
