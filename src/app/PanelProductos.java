package app;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableModel;
import modelo.InventarioProductos;
import modelo.MaterialPrimo;
import modelo.Producto;
import modelo.ProductoPersonalizado;
import modelo.ProductoRegular;
import modelo.ProductoTemporada;
import modelo.Receta;
import servicio.Negocio;

//panel para administrar el catalogo de productos, sus recetas y costos
public class PanelProductos extends JPanel {
    private static final long serialVersionUID = 1L;

    private final Negocio negocio;
    private final DefaultTableModel modelo;
    private final JTable tabla;
    private final javax.swing.JTextField busqueda = new javax.swing.JTextField(12);

    public PanelProductos(Negocio negocio) {
        this.negocio = negocio;
        setLayout(new BorderLayout(10, 10));

        //muestra nombre, precio, costo y codigo
        modelo = new DefaultTableModel(new Object[]{"Nombre", "Precio", "Costo", "Código"}, 0) {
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

        JButton detalle = new JButton("Detalle");
        detalle.addActionListener(e -> {
            int fila = tabla.getSelectedRow();
            if (fila < 0) mostrarError("Seleccione un producto.");
            else {
                Producto p = negocio.buscarProducto(modelo.getValueAt(fila, 0).toString()).getProducto();
                JOptionPane.showMessageDialog(this, p.describir());
            }
        });
        consultas.add(detalle);
        add(consultas, BorderLayout.NORTH);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton anadir = new JButton("Crear producto");
        JButton eliminar = new JButton("Eliminar");
        JButton editar = new JButton("Editar");
        JButton editarReceta = new JButton("Editar recetas");
        JButton calcularCosto = new JButton("Calcular costo");
        botones.add(anadir);
        botones.add(eliminar);
        botones.add(editar);
        botones.add(editarReceta);
        botones.add(calcularCosto);
        add(botones, BorderLayout.SOUTH);

        anadir.addActionListener(e -> crearProducto());
        eliminar.addActionListener(e -> eliminarProducto());
        editar.addActionListener(e -> editarProducto());
        editarReceta.addActionListener(e -> flujoEditarReceta());
        calcularCosto.addActionListener(e -> flujoCalcularCosto());
        actualizarTabla();
    }

    public void actualizarTabla() {
        modelo.setRowCount(0);
        String texto = busqueda.getText();
        Producto[] productos = texto.isBlank() ? negocio.getCatalogo() : negocio.buscarProductos(texto);
        for (Producto p : productos) {
            modelo.addRow(new Object[]{p.getNombre(), p.getPrecioPesos(), p.getCosto(), p.getCodigo()});
        }
    }

    private Producto obtenerSeleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            mostrarError("Seleccione un producto de la tabla.");
            return null;
        }
        String nombre = modelo.getValueAt(fila, 0).toString();
        InventarioProductos reg = negocio.buscarProducto(nombre);
        return reg == null ? null : reg.getProducto();
    }

    private void crearProducto() {
        try {
            String nombre = JOptionPane.showInputDialog(this, "Nombre del producto:");
            if (nombre == null || nombre.isBlank()) return;

            String precioTexto = JOptionPane.showInputDialog(this, "Precio en pesos:");
            if (precioTexto == null) return;
            long precio = Long.parseLong(precioTexto.trim());

            String codigo = JOptionPane.showInputDialog(this, "Código:");
            if (codigo == null) return;

            //no permitir nombre ni codigo repetidos
            if (negocio.buscarProducto(nombre) != null || negocio.existeCodigo(codigo, null)) {
                mostrarError("Ya existe un producto con el mismo nombre o el mismo código.");
                return;
            }

            String descripcion = JOptionPane.showInputDialog(this, "Descripción (opcional, deje vacío si no aplica):");
            if (descripcion == null) return;
            if (descripcion.isBlank()) descripcion = "N/A";

            String[] tipos = {"Regular", "De temporada", "Personalizado"};
            int tipo = JOptionPane.showOptionDialog(this, "Tipo de producto:", "Crear producto",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, tipos, tipos[0]);
            if (tipo < 0) return;

            Producto producto;
            if (tipo == 0) {
                producto = new ProductoRegular(nombre, codigo, precio, descripcion, false);
            } else if (tipo == 1) {
                String epoca = JOptionPane.showInputDialog(this, "Época festiva:");
                if (epoca == null) return;
                String descuento = JOptionPane.showInputDialog(this, "Descuento en pesos:");
                if (descuento == null) return;
                producto = new ProductoTemporada(nombre, codigo, precio, descripcion, epoca, Long.parseLong(descuento.trim()));
            } else {
                String especificaciones = JOptionPane.showInputDialog(this, "Especificaciones:");
                if (especificaciones == null) return;
                String recargo = JOptionPane.showInputDialog(this, "Recargo en pesos:");
                if (recargo == null) return;
                producto = new ProductoPersonalizado(nombre, codigo, precio, descripcion, false,
                        especificaciones, Long.parseLong(recargo.trim()));
            }

            //preguntar si desea configurar la receta ahora o despues
            String[] opsReceta = {"Dar receta ahora", "Más tarde"};
            int rReceta = JOptionPane.showOptionDialog(this, "¿Desea dar la receta ahora o más tarde?",
                    "Receta del producto", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, opsReceta, opsReceta[0]);
            if (rReceta == 0) {
                if (negocio.getInventarioPrimo().estaVacio()) {
                    mostrarError("No es posible dar la receta si no hay historial de ingredientes. Debe agregarlos en Inventario Primo.");
                } else {
                    JOptionPane.showMessageDialog(this, "Ingrese las cantidades necesarias para producir UN (1) solo producto.");
                    Receta receta = new Receta();
                    cicloAgregarIngredientes(receta);
                    if (!receta.estaVacia()) {
                        producto.setReceta(receta);
                    }
                }
            }

            //todo producto nuevo empieza con 0 existencias en inventario
            if (!negocio.registrarProducto(producto, 0)) {
                mostrarError("No se pudo registrar el producto. Revise el nombre o el espacio disponible.");
                return;
            }
            actualizarTabla();
        } catch (IllegalArgumentException | ArithmeticException error) {
            mostrarError("Revise que los valores numéricos sean válidos y no negativos.");
        }
    }

    private void cicloAgregarIngredientes(Receta receta) {
        while (true) {
            //filtramos para no volver a mostrar los ingredientes que ya estan en la receta
            List<MaterialPrimo> disponibles = new ArrayList<>();
            for (MaterialPrimo m : negocio.getInventarioPrimo().getMateriales()) {
                if (!receta.getIngredientesBase().containsKey(m.getNombre())) {
                    disponibles.add(m);
                }
            }
            if (disponibles.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Ya no hay más ingredientes disponibles para agregar.");
                break;
            }

            List<String> opciones = new ArrayList<>();
            opciones.add("Buscar por nombre...");
            for (MaterialPrimo m : disponibles) opciones.add(m.getNombre());

            Object elegido = JOptionPane.showInputDialog(this, "Seleccione un ingrediente:", "Ingredientes",
                    JOptionPane.QUESTION_MESSAGE, null, opciones.toArray(), opciones.get(0));
            if (elegido == null) break;

            MaterialPrimo matElegido;
            if (elegido.toString().equals("Buscar por nombre...")) {
                String q = JOptionPane.showInputDialog(this, "Escriba el nombre del ingrediente a buscar:");
                if (q == null || q.isBlank()) continue;
                List<MaterialPrimo> coincidencias = new ArrayList<>();
                for (MaterialPrimo m : disponibles) {
                    if (m.getNombre().toLowerCase().contains(q.trim().toLowerCase())) coincidencias.add(m);
                }
                if (coincidencias.isEmpty()) {
                    mostrarError("No se encontraron ingredientes disponibles con ese nombre.");
                    continue;
                }
                Object subElegido = JOptionPane.showInputDialog(this, "Coincidencias:", "Seleccionar",
                        JOptionPane.QUESTION_MESSAGE, null,
                        coincidencias.stream().map(MaterialPrimo::getNombre).toArray(), coincidencias.get(0).getNombre());
                if (subElegido == null) continue;
                matElegido = negocio.getInventarioPrimo().buscarPorNombre(subElegido.toString());
            } else {
                matElegido = negocio.getInventarioPrimo().buscarPorNombre(elegido.toString());
            }

            if (matElegido == null) continue;

            String unidadUsar = matElegido.getUnidadUsuario();
            if (matElegido.isMedible()) {
                String[] comp = matElegido.getUnidadesCompatibles();
                int uSel = JOptionPane.showOptionDialog(this, "Unidad para " + matElegido.getNombre() + ":",
                        "Unidad", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, comp, comp[0]);
                if (uSel < 0) continue;
                unidadUsar = comp[uSel];
            }

            String cantTxt = JOptionPane.showInputDialog(this, "Cantidad de " + matElegido.getNombre() + " (" + unidadUsar + "):");
            if (cantTxt == null) continue;
            try {
                double cant = Double.parseDouble(cantTxt.trim().replace(",", "."));
                if (cant <= 0) {
                    mostrarError("La cantidad debe ser mayor a cero.");
                    continue;
                }
                int conf = JOptionPane.showConfirmDialog(this,
                        "¿Confirmar " + cant + " " + unidadUsar + " de " + matElegido.getNombre() + "?",
                        "Confirmar ingrediente", JOptionPane.YES_NO_OPTION);
                if (conf == JOptionPane.YES_OPTION) {
                    double cantEnBase = matElegido.convertirABase(cant, unidadUsar);
                    receta.agregarOActualizarIngrediente(matElegido.getNombre(), cantEnBase);
                }
            } catch (NumberFormatException ex) {
                mostrarError("Ingrese un número válido.");
                continue;
            }

            int mas = JOptionPane.showConfirmDialog(this, "¿La receta lleva más ingredientes?",
                    "Continuar", JOptionPane.YES_NO_OPTION);
            if (mas != JOptionPane.YES_OPTION) break;
        }
    }

    private void eliminarProducto() {
        Producto p = obtenerSeleccionado();
        if (p == null) return;
        InventarioProductos inv = negocio.buscarInventario(p);
        //no se puede borrar si todavia tiene existencias en inventario
        if (inv != null && inv.getCantidadExistente() >= 1) {
            mostrarError("El producto tiene " + inv.getCantidadExistente() +
                    " existencias en inventario. Primero deben acabarse las existencias para poder borrarlo.");
            return;
        }
        if (negocio.eliminarProducto(p.getNombre())) {
            actualizarTabla();
        }
    }

    private void editarProducto() {
        Producto p = obtenerSeleccionado();
        if (p == null) return;

        //permite editar Nombre, Precio, Codigo y Descripcion
        String[] campos = {"Nombre", "Precio", "Código", "Descripción"};
        int sel = JOptionPane.showOptionDialog(this, "¿Qué desea editar de " + p.getNombre() + "?",
                "Editar producto", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, campos, campos[0]);
        if (sel < 0) return;

        try {
            if (sel == 0) {
                String nuevoNombre = JOptionPane.showInputDialog(this, "Nuevo nombre:", p.getNombre());
                if (nuevoNombre == null || nuevoNombre.isBlank()) return;
                InventarioProductos existente = negocio.buscarProducto(nuevoNombre);
                if (existente != null && existente.getProducto() != p) {
                    mostrarError("Ya existe otro producto con ese nombre.");
                    return;
                }
                p.setNombre(nuevoNombre.trim());
            } else if (sel == 1) {
                String nuevoPrecioTxt = JOptionPane.showInputDialog(this, "Nuevo precio:", p.getPrecioPesos());
                if (nuevoPrecioTxt == null) return;
                p.setPrecioPesos(Long.parseLong(nuevoPrecioTxt.trim()));
            } else if (sel == 2) {
                String nuevoCodigo = JOptionPane.showInputDialog(this, "Nuevo código:", p.getCodigo());
                if (nuevoCodigo == null || nuevoCodigo.isBlank()) return;
                if (negocio.existeCodigo(nuevoCodigo, p)) {
                    mostrarError("Ya existe otro producto con ese código.");
                    return;
                }
                p.setCodigo(nuevoCodigo.trim());
            } else if (sel == 3) {
                String nuevaDesc = JOptionPane.showInputDialog(this, "Nueva descripción:", p.getDescripcion());
                if (nuevaDesc == null) return;
                p.setDescripcion(nuevaDesc.isBlank() ? "N/A" : nuevaDesc.trim());
            }
            actualizarTabla();
        } catch (IllegalArgumentException ex) {
            mostrarError("Dato inválido: " + ex.getMessage());
        }
    }

    private void flujoEditarReceta() {
        Producto p = obtenerSeleccionado();
        if (p == null) return;

        if (p.getReceta() == null) {
            p.setReceta(new Receta());
        }
        Receta receta = p.getReceta();

        while (true) {
            //muestra a la derecha el resumen de la receta actual o N/A si está vacia
            JPanel contenedor = new JPanel(new BorderLayout(12, 10));
            JTextArea areaResumen = new JTextArea(receta.generarResumen(negocio.getInventarioPrimo()), 10, 22);
            areaResumen.setEditable(false);
            areaResumen.setBorder(BorderFactory.createTitledBorder("Receta actual"));
            contenedor.add(new JScrollPane(areaResumen), BorderLayout.EAST);

            JPanel centro = new JPanel(new BorderLayout());
            centro.add(new JLabel("<html>Producto: <b>" + p.getNombre() + "</b><br>Seleccione una opción para editar la receta:</html>"), BorderLayout.CENTER);
            centro.setPreferredSize(new Dimension(240, 120));
            contenedor.add(centro, BorderLayout.CENTER);

            String[] ops = {"Editar cantidades", "Agregar ingredientes", "Quitar ingredientes", "Acabar de editar receta"};
            int sel = JOptionPane.showOptionDialog(this, contenedor, "Editor de Recetas",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, ops, ops[0]);

            if (sel < 0 || sel == 3) {
                break;
            } else if (sel == 0) {
                if (submenuEditarCantidades(receta)) break;
            } else if (sel == 1) {
                if (negocio.getInventarioPrimo().estaVacio()) {
                    mostrarError("No hay ingredientes en Inventario Primo.");
                } else {
                    cicloAgregarIngredientes(receta);
                }
            } else if (sel == 2) {
                if (submenuQuitarIngredientes(receta)) break;
            }
        }
    }

    private boolean submenuEditarCantidades(Receta receta) {
        while (true) {
            List<String> lista = new ArrayList<>();
            lista.add("Volver a menú anterior");
            lista.add("Acabar de editar receta");
            lista.addAll(receta.getIngredientesBase().keySet());

            Object elegido = JOptionPane.showInputDialog(this, "Seleccione ingrediente para editar cantidad:",
                    "Editar cantidades", JOptionPane.QUESTION_MESSAGE, null, lista.toArray(), lista.get(0));
            if (elegido == null || elegido.toString().equals("Volver a menú anterior")) return false;
            if (elegido.toString().equals("Acabar de editar receta")) return true;

            String nombreMat = elegido.toString();
            MaterialPrimo mat = negocio.getInventarioPrimo().buscarPorNombre(nombreMat);
            String unidadUsar = (mat != null) ? mat.getUnidadUsuario() : "unds";
            if (mat != null && mat.isMedible()) {
                String[] comp = mat.getUnidadesCompatibles();
                int uSel = JOptionPane.showOptionDialog(this, "Unidad a ingresar:", "Unidad",
                        JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, comp, comp[0]);
                if (uSel < 0) continue;
                unidadUsar = comp[uSel];
            }

            String txt = JOptionPane.showInputDialog(this, "Nueva cantidad para " + nombreMat + " (" + unidadUsar + "):");
            if (txt == null) continue;
            try {
                double cant = Double.parseDouble(txt.trim().replace(",", "."));
                if (cant <= 0) {
                    mostrarError("La cantidad debe ser mayor a cero.");
                    continue;
                }
                int conf = JOptionPane.showConfirmDialog(this, "¿Confirmar cambio de cantidad?", "Confirmar", JOptionPane.YES_NO_OPTION);
                if (conf == JOptionPane.YES_OPTION) {
                    double enBase = (mat != null) ? mat.convertirABase(cant, unidadUsar) : cant;
                    receta.agregarOActualizarIngrediente(nombreMat, enBase);
                }
            } catch (NumberFormatException ex) {
                mostrarError("Número inválido.");
            }
        }
    }

    private boolean submenuQuitarIngredientes(Receta receta) {
        while (true) {
            List<String> lista = new ArrayList<>();
            lista.add("Volver a menú anterior");
            lista.add("Acabar de editar receta");
            lista.addAll(receta.getIngredientesBase().keySet());

            Object elegido = JOptionPane.showInputDialog(this, "Seleccione ingrediente a quitar:",
                    "Quitar ingredientes", JOptionPane.QUESTION_MESSAGE, null, lista.toArray(), lista.get(0));
            if (elegido == null || elegido.toString().equals("Volver a menú anterior")) return false;
            if (elegido.toString().equals("Acabar de editar receta")) return true;

            String nombreMat = elegido.toString();
            int conf = JOptionPane.showConfirmDialog(this, "¿Seguro que desea borrar '" + nombreMat + "' de la receta?",
                    "Confirmar eliminación", JOptionPane.YES_NO_OPTION);
            if (conf == JOptionPane.YES_OPTION) {
                receta.eliminarIngrediente(nombreMat);
            }
        }
    }

    private void flujoCalcularCosto() {
        Producto p = obtenerSeleccionado();
        if (p == null) return;

        if (p.getReceta() == null || p.getReceta().estaVacia()) {
            mostrarError("Solo se puede calcular el costo de productos con receta.");
            return;
        }

        int energia = JOptionPane.showConfirmDialog(this,
                "¿Quiere incluir gasto energético? (recomendado en caso de usar bastante nevera u horno)",
                "Gasto energético", JOptionPane.YES_NO_OPTION);
        if (energia == JOptionPane.CLOSED_OPTION) return;

        boolean conEnergia = (energia == JOptionPane.YES_OPTION);
        double costoBruto = p.getReceta().calcularCostoBruto(negocio.getInventarioPrimo(), conEnergia);
        long costoRedondeado = Math.round(costoBruto);
        long precioSugerido = Math.round(costoBruto * 1.19); // +19% sugerido

        p.setCosto(costoRedondeado);
        actualizarTabla();

        String mensaje = "Costo bruto: $" + costoRedondeado + "\nPrecio sugerido (+19%): $" + precioSugerido;
        String[] ops = {
            "Dejar precio actual ($" + p.getPrecioPesos() + ")",
            "Poner precio recomendado ($" + precioSugerido + ")",
            "Personalizar precio"
        };

        int sel = JOptionPane.showOptionDialog(this, mensaje, "Cálculo de costo",
                JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, ops, ops[1]);

        if (sel == 1) {
            p.setPrecioPesos(precioSugerido);
            actualizarTabla();
        } else if (sel == 2) {
            while (true) {
                String txt = JOptionPane.showInputDialog(this,
                        "Costo: $" + costoRedondeado + " | Recomendado (+19%): $" + precioSugerido + "\nIngrese el nuevo precio:");
                if (txt == null) break;
                try {
                    long nuevoPrecio = Long.parseLong(txt.trim());
                    if (nuevoPrecio < costoRedondeado) {
                        int insiste = JOptionPane.showConfirmDialog(this,
                                "El precio ingresado ($" + nuevoPrecio + ") está por debajo del costo ($" + costoRedondeado + ").\n" +
                                "Se recomienda colocar un precio mayor al costo del +19% ($" + precioSugerido + ").\n¿Desea insistir y dejar este precio menor?",
                                "Advertencia de precio", JOptionPane.YES_NO_OPTION);
                        if (insiste == JOptionPane.YES_OPTION) {
                            p.setPrecioPesos(nuevoPrecio);
                            actualizarTabla();
                            break;
                        }
                    } else {
                        p.setPrecioPesos(nuevoPrecio);
                        actualizarTabla();
                        break;
                    }
                } catch (NumberFormatException ex) {
                    mostrarError("Ingrese un valor numérico válido.");
                }
            }
        }
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Atención", JOptionPane.ERROR_MESSAGE);
    }
}