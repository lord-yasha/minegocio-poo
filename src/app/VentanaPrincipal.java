package app;

import java.awt.BorderLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import persistencia.ArchivoNegocio;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import modelo.Cliente;
import modelo.Detalle_pedido;
import modelo.Pedido;
import modelo.Direccion;
import modelo.InventarioProductos;
import servicio.Caja;
import servicio.Negocio;

public class VentanaPrincipal extends JFrame {

    private static final long serialVersionUID = 1L;

    private final Negocio negocio;
    private final Caja caja;
    private final CardLayout tarjetas = new CardLayout();
    private final JPanel contenido = new JPanel(tarjetas);
    private final PanelProductos panelProductos;
    private final PanelInventario panelInventario;
    private final PanelInventarioPrimo panelInventarioPrimo;
    private Pedido pedidoActual;

    public VentanaPrincipal(Negocio negocio, ArchivoNegocio archivo) {
        this.negocio = negocio;
        caja = negocio.getCaja();
        panelProductos = new PanelProductos(negocio);
        panelInventario = new PanelInventario(negocio);
        panelInventarioPrimo = new PanelInventarioPrimo(negocio);
        setTitle("MiNegocio");
        // Carga el logo desde src/recursos/logo.png y lo asigna como ícono de la ventana.
java.net.URL urlLogo = getClass().getResource("/recursos/logo.png");
if (urlLogo != null) {
    javax.swing.ImageIcon iconoLogo = new javax.swing.ImageIcon(urlLogo);
    setIconImage(iconoLogo.getImage());
}
        // Decidimos cuándo cerrar la ventana. Si falla el guardado, queda abierta para volver a intentar.
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent evento) {
                try {
                    archivo.guardar(negocio);
                    archivo.close();
                    dispose();
                } catch (IOException error) {
                    mostrarError("No se pudo completar el guardado. La ventana sigue abierta.\n" + error);
                }
            }
        });
        setSize(900, 560);
        setMinimumSize(new Dimension(700, 450));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel navegacion = new JPanel(new GridLayout(0, 1, 8, 8));
        navegacion.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 10));
        
        JLabel nombre = new JLabel("MiNegocio");
        nombre.setFont(nombre.getFont().deriveFont(Font.BOLD, 18f));
        navegacion.add(nombre);
        agregarBoton(navegacion, "Pedidos", "Pedidos");
        agregarBoton(navegacion, "Caja", "Caja");
        agregarBoton(navegacion, "Clientes", "Clientes");
        agregarBoton(navegacion, "Productos", "Productos");
        agregarBoton(navegacion, "Inventario", "Inventario");
        agregarBoton(navegacion, "Inventario Primo", "InventarioPrimo");
        JPanel lateral = new JPanel(new BorderLayout());
        lateral.add(navegacion, BorderLayout.NORTH);
        add(lateral, BorderLayout.WEST);

        contenido.add(crearPanelPedidos(), "Pedidos");
        contenido.add(crearPanelCaja(), "Caja");
        contenido.add(crearPanelClientes(), "Clientes");
        contenido.add(crearPanelProductos(), "Productos");
        contenido.add(crearPanelInventario(), "Inventario");
        contenido.add(crearPanelInventarioPrimo(), "InventarioPrimo");
        add(contenido, BorderLayout.CENTER);
        tarjetas.show(contenido, "Productos");
    }

    private void agregarBoton(JPanel panel, String texto, String tarjeta) {
        JButton boton = new JButton(texto);
        // Al pulsar el botón, actualizamos los datos de esa sección antes de mostrarla.
        boton.addActionListener(evento -> {
            if (tarjeta.equals("Productos")) panelProductos.actualizarTabla();
            if (tarjeta.equals("Inventario")) panelInventario.actualizarTabla();
            if (tarjeta.equals("InventarioPrimo")) panelInventarioPrimo.actualizarTabla();
            if (tarjeta.equals("Pedidos")) actualizarSelector();
            if (tarjeta.equals("Caja")) actualizarCaja();
            if (tarjeta.equals("Clientes")) actualizarClientes();
            tarjetas.show(contenido, tarjeta);
        });
        panel.add(boton);
    }

    private JPanel crearPanelProductos() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        panel.add(titulo("Productos"), BorderLayout.NORTH);
        panel.add(panelProductos, BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearPanelInventario() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        panel.add(titulo("Inventario"), BorderLayout.NORTH);
        panel.add(panelInventario, BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearPanelInventarioPrimo() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        panel.add(titulo("Inventario Primo"), BorderLayout.NORTH);
        panel.add(panelInventarioPrimo, BorderLayout.CENTER);
        return panel;
   }

    private JPanel crearPanelPedidos() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        panel.add(titulo("Pedidos"), BorderLayout.NORTH);
        JPanel centro = new JPanel(new BorderLayout(8, 8));
        JPanel seleccion = new JPanel(new FlowLayout(FlowLayout.LEFT));
        seleccion.add(new JLabel("Pedido"));
        seleccion.add(selectorPedido);
        JButton nuevo = new JButton("Nuevo");
        seleccion.add(nuevo);
        centro.add(seleccion, BorderLayout.NORTH);
        pedidosModelo = modeloTabla("Producto", "Cantidad", "Subtotal");
        centro.add(new JScrollPane(new JTable(pedidosModelo)), BorderLayout.CENTER);
        centro.add(totalPedido, BorderLayout.SOUTH);
        panel.add(centro, BorderLayout.CENTER);
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botones.add(anadir);
        botones.add(cobrar);
        botones.add(cancelar);
        botones.add(entregar);
        panel.add(botones, BorderLayout.SOUTH);
        selectorPedido.addActionListener(evento -> {
            // La primera posición del selector es 0 y corresponde al pedido número 1.
            pedidoActual = negocio.buscarPedido(selectorPedido.getSelectedIndex() + 1);
            actualizarPedidos();
        });
        nuevo.addActionListener(evento -> {
            String telefono = JOptionPane.showInputDialog(this, "Teléfono del cliente (vacío para mostrador):");
            if (telefono == null) return;
            Pedido pedido = negocio.crearPedido(telefono.isBlank() ? null : telefono);
            if (pedido == null) {
                mostrarError("Cliente desconocido o registro de pedidos lleno.");
                return;
            }
            String cliente = pedido.getCliente() == null ? "Mostrador" : pedido.getCliente().getNombre();
            selectorPedido.addItem("#" + pedido.getNumero() + " · " + cliente);
            selectorPedido.setSelectedIndex(pedido.getNumero() - 1);
        });
        entregar.addActionListener(evento -> {
            if (!pedidoActual.entregar()) mostrarError("El pedido debe estar pagado.");
            actualizarPedidos();
        });
        anadir.addActionListener(evento -> {
            String nombreProducto = JOptionPane.showInputDialog(this, "Nombre del producto:");
            if (nombreProducto == null) return;
            InventarioProductos registro = negocio.buscarProducto(nombreProducto);
            if (registro == null) {
                mostrarError("No se encontró el producto.");
                return;
            }
            String cantidadTexto = JOptionPane.showInputDialog(this, "Cantidad:");
            if (cantidadTexto == null) return;
            try {
                int cantidad = Integer.parseInt(cantidadTexto.trim());
                if (!negocio.agregarAlPedido(pedidoActual, registro.getProducto(), cantidad)) {
                    mostrarError("No se pudo añadir. Revise la cantidad y las existencias.");
                }
                actualizarPedidos();
            } catch (NumberFormatException | ArithmeticException error) {
                mostrarError("Ingrese una cantidad válida.");
            }
        });
        cobrar.addActionListener(evento -> {
            if (pedidoActual == null) {
                mostrarError("Seleccione o cree un pedido.");
                return;
            }
            String texto = JOptionPane.showInputDialog(this, "Dinero recibido:");
            if (texto == null) return;
            try {
                caja.cobrar(pedidoActual, negocio, Long.parseLong(texto.trim()));
                JOptionPane.showMessageDialog(this, caja.getMensaje());
                actualizarPedidos();
            } catch (NumberFormatException | ArithmeticException error) {
                mostrarError("Ingrese un valor válido.");
            }
        });
        cancelar.addActionListener(evento -> {
            if (pedidoActual == null || !pedidoActual.cancelar()) {
                mostrarError("No hay un pedido que pueda cancelarse.");
            } else {
                actualizarPedidos();
            }
        });
        actualizarPedidos();
        return panel;
    }

    private final javax.swing.JComboBox<String> selectorPedido = new javax.swing.JComboBox<>();
    private final JLabel totalPedido = new JLabel();
    private final JButton anadir = new JButton("Añadir producto");
    private final JButton cobrar = new JButton("Cobrar");
    private final JButton cancelar = new JButton("Cancelar");
    private final JButton entregar = new JButton("Entregar");
    private DefaultTableModel pedidosModelo;

    private DefaultTableModel modeloTabla(String... columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
    }

    private void actualizarSelector() {
        int seleccionado = selectorPedido.getSelectedIndex();
        selectorPedido.removeAllItems();
        for (Pedido pedido : negocio.consultarPedidos(false, false)) {
            String cliente = pedido.getCliente() == null ? "Mostrador" : pedido.getCliente().getNombre();
            selectorPedido.addItem("#" + pedido.getNumero() + " · " + cliente);
        }
        selectorPedido.setSelectedIndex(seleccionado);
        actualizarPedidos();
    }

    private void actualizarPedidos() {
        pedidosModelo.setRowCount(0);
        boolean abierto = pedidoActual != null && pedidoActual.getEstado() == 'c';
        // Si el pedido ya está pagado, podemos entregarlo, pero ya no podemos añadir productos.
        boolean editable = abierto && !pedidoActual.isPagado();
        anadir.setEnabled(editable);
        cancelar.setEnabled(editable);
        cobrar.setEnabled(editable && !pedidoActual.estaVacio());
        entregar.setEnabled(abierto && pedidoActual.isPagado());
        if (pedidoActual == null) {
            totalPedido.setText("Total   $ 0");
            return;
        }
        for (int i = 0; i < pedidoActual.getCantidadDetalles(); i++) {
            Detalle_pedido linea = pedidoActual.getDetalle(i);
            pedidosModelo.addRow(new Object[] {linea.getProducto().getNombre(), linea.getCantidad(), linea.getSubtotal()});
        }
        String estado = "En curso";
        if (pedidoActual.isPagado()) estado = "Pagado";
        if (pedidoActual.getEstado() == 'e') estado = "Entregado";
        if (pedidoActual.getEstado() == 'x') estado = "Cancelado";
        totalPedido.setText("Total   $ " + pedidoActual.calcularTotal() + "     ·     " + estado);
    }

    private JPanel crearPanelCaja() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        panel.add(titulo("Caja"), BorderLayout.NORTH);
        cajaModelo = modeloTabla("Pedido", "Cliente", "Total");
        panel.add(totalCaja, BorderLayout.SOUTH);
        panel.add(new JScrollPane(new JTable(cajaModelo)), BorderLayout.CENTER);
        return panel;
    }

    private final JLabel totalCaja = new JLabel();
    private DefaultTableModel cajaModelo;

    private void actualizarCaja() {
        cajaModelo.setRowCount(0);
        totalCaja.setText("Total cobrado   $ " + caja.getTotalVentas());
        for (Pedido pedido : negocio.consultarPedidos(false, true)) {
            String cliente = pedido.getCliente() == null ? "Mostrador" : pedido.getCliente().getNombre();
            cajaModelo.addRow(new Object[] {pedido.getNumero(), cliente, pedido.calcularTotal()});
        }
    }

    private JPanel crearPanelClientes() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        panel.add(titulo("Clientes"), BorderLayout.NORTH);
        clientesModelo = modeloTabla("Nombre", "Teléfono");
        JTable tabla = new JTable(clientesModelo);
        panel.add(new JScrollPane(tabla), BorderLayout.CENTER);
        JButton anadir = new JButton("Añadir");
        anadir.addActionListener(evento -> editarCliente(null));
        JButton editar = new JButton("Editar");
        editar.addActionListener(evento -> {
            Cliente cliente = negocio.getCliente(tabla.getSelectedRow());
            if (cliente == null) mostrarError("Seleccione un cliente.");
            else editarCliente(cliente);
        });
        JButton eliminar = new JButton("Eliminar");
        eliminar.addActionListener(evento -> {
            Cliente cliente = negocio.getCliente(tabla.getSelectedRow());
            if (cliente == null) {
                mostrarError("Seleccione un cliente.");
            } else if (JOptionPane.showConfirmDialog(this, "¿Eliminar a " + cliente.getNombre() + "?",
                    "Clientes", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                negocio.eliminarCliente(cliente.getNumero());
                actualizarClientes();
            }
        });
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botones.add(anadir);
        botones.add(editar);
        botones.add(eliminar);
        panel.add(botones, BorderLayout.SOUTH);
        return panel;
    }

    private DefaultTableModel clientesModelo;

    private void actualizarClientes() {
        clientesModelo.setRowCount(0);
        for (int i = 0; i < negocio.getCantidadClientes(); i++) {
            Cliente cliente = negocio.getCliente(i);
            clientesModelo.addRow(new Object[] {cliente.getNombre(), cliente.getNumero()});
        }
    }

    // Usamos el mismo formulario para registrar y editar. Si recibimos null, los campos aparecen vacíos.
    private void editarCliente(Cliente cliente) {
        JPanel campos = new JPanel(new GridLayout(0, 2, 5, 5));
        Direccion direccion = cliente == null ? null : cliente.getDireccion();
        JTextField nombre = campo(campos, "Nombre", cliente == null ? "" : cliente.getNombre());
        JTextField telefono = campo(campos, "Teléfono", cliente == null ? "" : cliente.getNumero());
        JTextField respaldo = campo(campos, "Contacto de respaldo", cliente == null ? "" : cliente.getPersonaRespaldo());
        JTextField numero = campo(campos, "Teléfono de respaldo", cliente == null ? "" : cliente.getNumeroRespaldo());
        JTextField calle = campo(campos, "Dirección (opcional)", direccion == null ? "" : direccion.getDireccion());
        JTextField indicaciones = campo(campos, "Indicaciones", direccion == null ? "" : direccion.getIndicaciones());
        javax.swing.JCheckBox lejos = new javax.swing.JCheckBox("Fuera de cobertura");
        campos.add(lejos);
        int opcion = JOptionPane.showConfirmDialog(this, campos, cliente == null ? "Añadir cliente" : "Editar cliente",
                JOptionPane.OK_CANCEL_OPTION);
        if (opcion != JOptionPane.OK_OPTION) return;
        Direccion nueva = calle.getText().isBlank() ? null :
                new Direccion(lejos.isSelected(), calle.getText().trim(), indicaciones.getText().trim());
        if (!negocio.guardarCliente(cliente, nombre.getText(), telefono.getText(), respaldo.getText(), numero.getText(), nueva)) {
            mostrarError("Revise el nombre, el teléfono y que el número no esté repetido.");
            return;
        }
        if (nueva != null && nueva.getLejos()) mostrarError("La dirección está fuera de cobertura y no se guardó.");
        actualizarClientes();
    }

    private JTextField campo(JPanel panel, String etiqueta, String valor) {
        panel.add(new JLabel(etiqueta));
        JTextField texto = new JTextField(valor, 16);
        panel.add(texto);
        return texto;
    }

    private JLabel titulo(String texto) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(etiqueta.getFont().deriveFont(Font.BOLD, 20f));
        etiqueta.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
        return etiqueta;
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Atención", JOptionPane.ERROR_MESSAGE);
    }
}
