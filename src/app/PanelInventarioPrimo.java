package app;

import excepciones.CantidadInvalidaException;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import modelo.MaterialPrimo;
import servicio.InventarioPrimo;
import servicio.Negocio;

//panel para gestionar las materias primas (Inventario Primo)
public class PanelInventarioPrimo extends JPanel {
    private static final long serialVersionUID = 1L;

    private final InventarioPrimo inventarioPrimo;
    private final DefaultTableModel modeloTabla;
    private final JTable tabla;
    private final JButton btnAgregarCant = new JButton("Agregar cantidad");
    private final JButton btnRestarCant = new JButton("Restar cantidad");
    private final JButton btnModificar = new JButton("Modificar producto");

    public PanelInventarioPrimo(Negocio negocio) {
        this.inventarioPrimo = negocio.getInventarioPrimo();
        setLayout(new BorderLayout(10, 10));

        //la tabla solo muestra el nombre y la cantidad disponible, los costos promedio quedaran ocultos
        modeloTabla = new DefaultTableModel(new Object[]{"Material / Materia Prima", "Disponible"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tabla = new JTable(modeloTabla);
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnNuevo = new JButton("Agregar nuevo material");
        botones.add(btnNuevo);
        botones.add(btnAgregarCant);
        botones.add(btnRestarCant);
        botones.add(btnModificar);
        add(botones, BorderLayout.SOUTH);

        btnNuevo.addActionListener(e -> flujoNuevoMaterial());
        btnAgregarCant.addActionListener(e -> flujoAgregarCantidad());
        btnRestarCant.addActionListener(e -> flujoRestarCantidad());
        btnModificar.addActionListener(e -> flujoModificarProducto());

        actualizarTabla();
    }

    public void actualizarTabla() {
        modeloTabla.setRowCount(0);
        for (MaterialPrimo m : inventarioPrimo.getMateriales()) {
            modeloTabla.addRow(new Object[]{m.getNombre(), m.formatearCantidad()});
        }
        //las opciones de agregar, restar y modificar solo se habilitan cuando hay al menos un ingrediente
        boolean hayProductos = !inventarioPrimo.estaVacio();
        btnAgregarCant.setEnabled(hayProductos);
        btnRestarCant.setEnabled(hayProductos);
        btnModificar.setEnabled(hayProductos);
    }

    private MaterialPrimo obtenerSeleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            mostrarError("Seleccione un material de la tabla primero.");
            return null;
        }
        String nombre = modeloTabla.getValueAt(fila, 0).toString();
        return inventarioPrimo.buscarPorNombre(nombre);
    }

    //pide un numero decimal y repite si el usuario escribe cualquier cosa no numerica
    private double pedirDouble(String mensaje) {
        while (true) {
            String txt = JOptionPane.showInputDialog(this, mensaje);
            if (txt == null) return Double.NaN;
            try {
                double val = Double.parseDouble(txt.trim().replace(",", "."));
                if (val <= 0) {
                    mostrarError("El valor debe ser un número mayor que cero.");
                    continue;
                }
                return val;
            } catch (NumberFormatException ex) {
                mostrarError("Solo se aceptan números. Cierre esta ventana e intente escribir nuevamente.");
            }
        }
    }

    private void flujoNuevoMaterial() {
        String nombreRaw = JOptionPane.showInputDialog(this, "Nombre del material o materia prima:");
        if (nombreRaw == null || nombreRaw.isBlank()) return;
        String nombreFormateado = MaterialPrimo.capitalizarPalabras(nombreRaw);
        if (inventarioPrimo.buscarPorNombre(nombreFormateado) != null) {
            mostrarError("Ese material ya existe en el inventario primo.");
            return;
        }

        //pregunta si es medible con botón "?" en la esquina derecha para ver ejemplos
        JPanel panelPreg = new JPanel(new BorderLayout(10, 0));
        panelPreg.add(new JLabel("¿El producto es medible?"), BorderLayout.CENTER);
        JButton btnAyuda = new JButton("?");
        btnAyuda.addActionListener(ev -> JOptionPane.showMessageDialog(this,
            "Producto medible: leche, harina, chocolate, siendo medibles en L o ml, gr o lb, oz o gr, respectivamente.\n" +
            "Producto no medible: huevo, sobre de salsa, que se medirá en cantidad, siendo medido en unds (unidades) por defecto, " +
            "o si gusta crear su unidad, ejemplo \"sobres\" tal que sería \"x unds de huevo\" o \"x sobres de sobre de salsa\".",
            "Ejemplos de medición", JOptionPane.INFORMATION_MESSAGE));
        panelPreg.add(btnAyuda, BorderLayout.EAST);

        String[] opciones = {"Sí", "No"};
        int resp = JOptionPane.showOptionDialog(this, panelPreg, "Tipo de medición",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, opciones, opciones[0]);
        if (resp < 0) return;
        boolean esMedible = (resp == 0);

        String unidadElegida;
        if (esMedible) {
            String[] unidades = {"kg", "gr", "lb", "L", "ml", "oz", "Cambiar a no medible"};
            int sel = JOptionPane.showOptionDialog(this, "Seleccione la unidad de medida:", "Unidad",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, unidades, unidades[0]);
            if (sel < 0) return;
            if (sel == 6) {
                esMedible = false;
                unidadElegida = pedirUnidadNoMedible();
                if (unidadElegida == null) return;
            } else {
                unidadElegida = unidades[sel];
            }
        } else {
            unidadElegida = pedirUnidadNoMedible();
            if (unidadElegida == null) return;
        }

        double cantidad = pedirDouble("Ingrese la cantidad (" + unidadElegida + "):");
        if (Double.isNaN(cantidad)) return;

        double valorTotal = pedirDouble("Ingresa el valor total, no el precio unitario:");
        if (Double.isNaN(valorTotal)) return;

        MaterialPrimo nuevo = new MaterialPrimo(nombreFormateado, esMedible, unidadElegida, cantidad, valorTotal);
        inventarioPrimo.agregarNuevoMaterial(nuevo);
        actualizarTabla();
        JOptionPane.showMessageDialog(this, "Material registrado:\n" + nuevo.getResumenInventario());
    }

    private String pedirUnidadNoMedible() {
        String[] ops = {"Usar 'unds' por defecto", "Crear unidad propia"};
        int r = JOptionPane.showOptionDialog(this, "Unidad para producto no medible:", "Unidad",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, ops, ops[0]);
        if (r < 0) return null;
        if (r == 0) return "unds";
        String propia = JOptionPane.showInputDialog(this, "Escriba el nombre de su unidad (ej. sobres, cajas):");
        if (propia == null || propia.isBlank()) return "unds";
        return propia.trim();
    }

    private void flujoAgregarCantidad() {
        MaterialPrimo mat = obtenerSeleccionado();
        if (mat == null) return;

        //muestra las 3 opciones con el detalle del ultimo valor y el promedio entre parentesis
        JPanel panelOpciones = new JPanel(new GridLayout(0, 1, 5, 5));
        panelOpciones.add(new JLabel("<html><b>1. Usar último registrado</b><br>(" + mat.formatearPrecioInfo(true) + ")</html>"));
        panelOpciones.add(new JLabel("<html><b>2. Usar promedio registrado</b><br>(" + mat.formatearPrecioInfo(false) + ")</html>"));
        panelOpciones.add(new JLabel("<html><b>3. Usar valores nuevos</b></html>"));

        String[] botones = {"Usar último registrado", "Usar promedio registrado", "Usar valores nuevos"};
        int opcion = JOptionPane.showOptionDialog(this, panelOpciones, "Agregar cantidad a " + mat.getNombre(),
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, botones, botones[0]);
        if (opcion < 0) return;

        String unidadUsar = mat.getUnidadUsuario();
        if (mat.isMedible()) {
            String[] compatibles = mat.getUnidadesCompatibles();
            int uSel = JOptionPane.showOptionDialog(this, "Seleccione la unidad a agregar:", "Unidad",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, compatibles, compatibles[0]);
            if (uSel < 0) return;
            unidadUsar = compatibles[uSel];
        }

        double cantAgregar = pedirDouble("Cantidad a agregar (" + unidadUsar + "):");
        if (Double.isNaN(cantAgregar)) return;

        if (opcion == 0 || opcion == 1) {
            boolean usarUltimo = (opcion == 0);
            double costoUnitBase = usarUltimo ? mat.getUltimoCostoBase() : mat.getCostoPromedioBase();
            double costoEstimado = mat.convertirABase(cantAgregar, unidadUsar) * costoUnitBase;
            int conf = JOptionPane.showConfirmDialog(this,
                    "Resumen:\nMaterial: " + mat.getNombre() +
                    "\nCantidad a agregar: " + cantAgregar + " " + unidadUsar +
                    "\nCosto calculado: $" + String.format("%.2f", costoEstimado) +
                    "\n¿Confirmar?", "Confirmar ingreso", JOptionPane.YES_NO_OPTION);
            if (conf == JOptionPane.YES_OPTION) {
                mat.agregarConCostoUnitarioBase(cantAgregar, unidadUsar, costoUnitBase);
                actualizarTabla();
            }
        } else {
            double costoTotalNuevo = pedirDouble("Ingrese el precio total de lo que quiere agregar:");
            if (Double.isNaN(costoTotalNuevo)) return;
            int conf = JOptionPane.showConfirmDialog(this,
                    "Resumen:\nMaterial: " + mat.getNombre() +
                    "\nCantidad a agregar: " + cantAgregar + " " + unidadUsar +
                    "\nPrecio total: $" + String.format("%.2f", costoTotalNuevo) +
                    "\n¿Confirmar?", "Confirmar ingreso", JOptionPane.YES_NO_OPTION);
            if (conf == JOptionPane.YES_OPTION) {
                mat.agregarConCostoTotal(cantAgregar, unidadUsar, costoTotalNuevo);
                actualizarTabla();
            }
        }
    }

    private void flujoRestarCantidad() {
        MaterialPrimo mat = obtenerSeleccionado();
        if (mat == null) return;

        String unidadUsar = mat.getUnidadUsuario();
        if (mat.isMedible()) {
            String[] compatibles = mat.getUnidadesCompatibles();
            int uSel = JOptionPane.showOptionDialog(this, "Seleccione la unidad a restar:", "Unidad",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, compatibles, compatibles[0]);
            if (uSel < 0) return;
            unidadUsar = compatibles[uSel];
        }

        while (true) {
            double cantRestar = pedirDouble("Cantidad a restar (" + unidadUsar + "):");
            if (Double.isNaN(cantRestar)) return;

            double cantEnBase = mat.convertirABase(cantRestar, unidadUsar);
            if (cantEnBase > mat.getCantidadBase() + 1e-6) {
                mostrarError("Está quitando más de lo que hay (" + mat.formatearCantidad() + "). Intente quitar otra cantidad.");
                continue;
            }

            int conf = JOptionPane.showConfirmDialog(this,
                    "Resumen de salida:\nMaterial: " + mat.getNombre() +
                    "\nCantidad a restar: " + cantRestar + " " + unidadUsar +
                    "\n¿Confirmar?", "Confirmar resta", JOptionPane.YES_NO_OPTION);
            if (conf == JOptionPane.YES_OPTION) {
                try {
                    mat.restarCantidad(cantRestar, unidadUsar);
                    actualizarTabla();
                } catch (CantidadInvalidaException ex) {
                    mostrarError(ex.getMessage());
                }
            }
            break;
        }
    }

    private void flujoModificarProducto() {
        MaterialPrimo mat = obtenerSeleccionado();
        if (mat == null) return;

        String[] ops = {"Modificar nombre", "Modificar cantidad", "Modificar precio promedio"};
        int sel = JOptionPane.showOptionDialog(this, "¿Qué desea modificar de " + mat.getNombre() + "?",
                "Modificar material", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, ops, ops[0]);
        if (sel < 0) return;

        if (sel == 0) {
            String nuevoNombre = JOptionPane.showInputDialog(this, "Nuevo nombre para el producto:", mat.getNombre());
            if (nuevoNombre == null || nuevoNombre.isBlank()) return;
            String formateado = MaterialPrimo.capitalizarPalabras(nuevoNombre);
            int conf = JOptionPane.showConfirmDialog(this, "¿Cambiar nombre a '" + formateado + "'?",
                    "Confirmar", JOptionPane.YES_NO_OPTION);
            if (conf == JOptionPane.YES_OPTION) {
                mat.setNombre(formateado);
                actualizarTabla();
            }
        } else if (sel == 1) {
            String[] subOps = {"Agregar o restar", "Hacer una corrección"};
            int sub = JOptionPane.showOptionDialog(this, "¿Se refiere a agregar/restar o hacer una corrección?",
                    "Modificar cantidad", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, subOps, subOps[0]);
            if (sub == 0) {
                JOptionPane.showMessageDialog(this, "Debe escoger la opción 'Agregar cantidad' o la opción 'Restar cantidad' en el menú principal de Inventario Primo.");
            } else if (sub == 1) {
                double nuevaCant = pedirDouble("Ingrese la corrección de cantidad en " + mat.getUnidadUsuario() + ":");
                if (Double.isNaN(nuevaCant)) return;
                int c1 = JOptionPane.showConfirmDialog(this,
                        "¿Confirmar corrección a " + nuevaCant + " " + mat.getUnidadUsuario() + "?\n(Nota: Esto no afectará al precio promedio).",
                        "Confirmación 1 de 2", JOptionPane.YES_NO_OPTION);
                if (c1 == JOptionPane.YES_OPTION) {
                    int c2 = JOptionPane.showConfirmDialog(this,
                            "Segunda confirmación: ¿Está seguro de aplicar esta corrección?",
                            "Confirmación 2 de 2", JOptionPane.YES_NO_OPTION);
                    if (c2 == JOptionPane.YES_OPTION) {
                        mat.corregirCantidad(nuevaCant);
                        actualizarTabla();
                    }
                }
            }
        } else if (sel == 2) {
            int confIni = JOptionPane.showConfirmDialog(this,
                    "Precio promedio actual:\n" + mat.formatearPrecioInfo(false) + "\n\n¿En verdad quiere modificarlo?",
                    "Modificar precio promedio", JOptionPane.YES_NO_OPTION);
            if (confIni != JOptionPane.YES_OPTION) return;

            String adv = mat.usaUnidadMayor()
                    ? "ADVERTENCIA: Al hacerlo no será posible volver al anterior.\nSolo es necesario ingresar el precio de la unidad de medida mayor (" + mat.getUnidadUsuario() + ")."
                    : "ADVERTENCIA: Al hacerlo no será posible volver al anterior.";
            double nuevoPrecioUsuario = pedirDouble(adv + "\n\nIngrese el nuevo precio promedio por 1 " + mat.getUnidadUsuario() + ":");
            if (Double.isNaN(nuevoPrecioUsuario)) return;

            String viejoInfo = mat.formatearPrecioInfo(false);
            double nuevoBase = nuevoPrecioUsuario / mat.getFactorBase();
            String nuevoInfo = mat.usaUnidadMayor()
                    ? "1 " + mat.getUnidadUsuario() + ": $" + nuevoPrecioUsuario + " ó 1 " + mat.getUnidadBase() + ": $" + String.format("%.4f", nuevoBase)
                    : "1 " + mat.getUnidadBase() + ": $" + nuevoPrecioUsuario;

            int confFinal = JOptionPane.showConfirmDialog(this,
                    "Precio promedio antiguo:\n" + viejoInfo + "\n\nNuevo precio promedio:\n" + nuevoInfo + "\n\n¿Confirmar cambio?",
                    "Última confirmación", JOptionPane.YES_NO_OPTION);
            if (confFinal == JOptionPane.YES_OPTION) {
                mat.modificarPrecioPromedioDesdeUnidadUsuario(nuevoPrecioUsuario);
                actualizarTabla();
            }
        }
    }

    private void mostrarError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Atención", JOptionPane.ERROR_MESSAGE);
    }
}