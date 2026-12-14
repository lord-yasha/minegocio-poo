package servicio;

import modelo.Cliente;
import modelo.Pedido;
import modelo.Estanteria;
import modelo.Direccion;

import modelo.InventarioProductos;
import modelo.Producto;

public class Negocio implements java.io.Serializable {
    private static final long serialVersionUID = 1L;


    // La caja se guarda junto con los pedidos y el inventario del negocio.
    private final Caja caja = new Caja();

    public Caja getCaja() {
        return caja;
    }

    // Arreglo con espacio para guardar referencias a 100 clientes.
    // Al crearlo, todas sus posiciones contienen null.
    // Esto NO crea 100 objetos Cliente.
    private final Cliente[] clientes = new Cliente[100];

    // Indica cuántas posiciones del arreglo estamos utilizando.
    // También señala dónde guardaremos el siguiente cliente.
    private int cantidadClientes = 0;

    // Cada posición guarda un registro con su producto y existencias.
    // Al principio, las 100 posiciones contienen null.
    private final InventarioProductos[] inventario =
            new InventarioProductos[100];

    // Cuenta los productos registrados, no la suma de sus unidades.
    // Ejemplo: 10 panes y 5 pasteles son 2 productos registrados.
    private int cantidadProductos = 0;

    // Conservamos los pedidos entregados y cancelados en el arreglo para poder consultar el historial.
    private final Pedido[] pedidos = new Pedido[100];
    private int cantidadPedidos;
    private final Estanteria estanteria = new Estanteria(3, 4);

    //guarda las materias primas del negocio junto con el resto de datos
    private InventarioPrimo inventarioPrimo = new InventarioPrimo();

        public InventarioPrimo getInventarioPrimo() {
            if (inventarioPrimo == null) {
                inventarioPrimo = new InventarioPrimo();
        }
        return inventarioPrimo;
    }

    public Estanteria getEstanteria() {
        return estanteria;
    }

    // Un pedido sin teléfono corresponde a una venta de mostrador.
    public Pedido crearPedido(String numero) {
        if (cantidadPedidos == pedidos.length) {
            return null;
        }
        Cliente cliente = buscarCliente(numero);
        if (numero != null && cliente == null) {
            return null;
        }
        int consecutivo = cantidadPedidos + 1;
        Pedido pedido = cliente == null ? new Pedido(consecutivo) : new Pedido(consecutivo, cliente);
        pedidos[cantidadPedidos] = pedido;
        cantidadPedidos++;
        return pedido;
    }

    public int getCantidadPedidos() {
        return cantidadPedidos;
    }

    public Pedido buscarPedido(int numero) {
        if (numero < 1 || numero > cantidadPedidos) {
            return null;
        }
        return pedidos[numero - 1];
    }

    // Recorremos solo los pedidos guardados para preparar cada consulta de caja.
    public Pedido[] consultarPedidos(boolean soloEnCurso, boolean soloPagados) {
        Pedido[] encontrados = new Pedido[cantidadPedidos];
        int cantidad = 0;
        for (int i = 0; i < cantidadPedidos; i++) {
            Pedido pedido = pedidos[i];
            if ((!soloEnCurso || pedido.getEstado() == 'c') && (!soloPagados || pedido.isPagado())) {
                encontrados[cantidad] = pedido;
                cantidad++;
            }
        }
        Pedido[] resultado = new Pedido[cantidad];
        for (int i = 0; i < cantidad; i++) {
            resultado[i] = encontrados[i];
        }
        return resultado;
    }

    // Sumamos las unidades que ya tiene el pedido para evitar pedir más de las que hay en inventario.
    public boolean agregarAlPedido(Pedido pedido, Producto producto, int cantidad) {
        InventarioProductos registro = buscarInventario(producto);
        if (pedido == null || buscarPedido(pedido.getNumero()) != pedido || registro == null
                || cantidad <= 0 || pedido.getCantidadSolicitada(producto) + cantidad > registro.getCantidadExistente()) {
            return false;
        }
        return pedido.agregarDetalle(producto, cantidad);
    }

    // El arreglo reúne las tres clases de producto. Cada posición apunta al mismo producto que hay en inventario.
    public Producto[] getCatalogo() {
        Producto[] catalogo = new Producto[cantidadProductos];
        for (int i = 0; i < cantidadProductos; i++) {
            catalogo[i] = inventario[i].getProducto();
        }
        return catalogo;
    }

    public Producto[] buscarProductos(String texto) {
        Producto[] encontrados = new Producto[cantidadProductos];
        int cantidad = 0;
        if (texto != null && !texto.isBlank()) {
            String parte = texto.trim().toLowerCase(java.util.Locale.ROOT);
            for (Producto producto : getCatalogo()) {
                if (producto.getNombre().toLowerCase(java.util.Locale.ROOT).contains(parte)) {
                    encontrados[cantidad] = producto;
                    cantidad++;
                }
            }
        }
        Producto[] resultado = new Producto[cantidad];
        for (int i = 0; i < cantidad; i++) {
            resultado[i] = encontrados[i];
        }
        return resultado;
    }

    public int getCantidadClientes() {
        // Devuelve cuántos clientes están registrados en este negocio.
        return cantidadClientes;
    }

    public Cliente buscarCliente(String numero) {
        // Si no recibimos un teléfono válido, no podemos buscar.
        if (numero == null || numero.isBlank()) {
            return null;
        }

        // Quitamos espacios al principio y al final del teléfono.
        String numeroBuscado = numero.trim();

        // Recorremos únicamente las posiciones ocupadas.
        // i empieza en 0 porque los arreglos se numeran desde cero.
        for (int i = 0; i < cantidadClientes; i++) {

            // clientes[i] obtiene el cliente de esa posición.
            // equals compara el contenido de los teléfonos.
            if (numeroBuscado.equals(clientes[i].getNumero().trim())) {
                return clientes[i]; // Encontramos al cliente.
            }
        }

        // Terminamos el recorrido sin encontrar coincidencias.
        return null;
    }

    // Validamos todos los campos antes de cambiar los datos del cliente.
    public boolean guardarCliente(Cliente cliente, String nombre, String telefono, String respaldo,
                                  String numeroRespaldo, Direccion direccion) {
        if (nombre == null || nombre.isBlank() || telefono == null || telefono.isBlank()) return false;
        if (cliente == null) {
            return registrarCliente(new Cliente(nombre.trim(), telefono.trim(), respaldo, numeroRespaldo, direccion));
        }
        Cliente registrado = buscarCliente(telefono);
        if (buscarCliente(cliente.getNumero()) != cliente || (registrado != null && registrado != cliente)) return false;
        cliente.setNombre(nombre.trim());
        cliente.setNumero(telefono.trim());
        cliente.setPersonaRespaldo(respaldo == null || respaldo.isBlank() ? "N/A" : respaldo.trim());
        cliente.setNumeroRespaldo(numeroRespaldo == null || numeroRespaldo.isBlank() ? "N/A" : numeroRespaldo.trim());
        cliente.setDireccion(direccion);
        return true;
    }

    public boolean registrarCliente(Cliente cliente) {
        // Rechazamos una referencia vacía.
        if (cliente == null) {
            return false;
        }

        // El cliente debe tener nombre y teléfono.
        if (cliente.getNombre() == null
                || cliente.getNombre().isBlank()
                || cliente.getNumero() == null
                || cliente.getNumero().isBlank()) {
            return false;
        }

        // length indica la capacidad del arreglo: en este caso, 100.
        // Si ya está lleno, no intentamos escribir fuera de sus límites.
        if (cantidadClientes >= clientes.length) {
            return false;
        }

        // No permitimos registrar otro cliente con el mismo teléfono.
        if (buscarCliente(cliente.getNumero()) != null) {
            return false;
        }

        // Guardamos al cliente en la primera posición disponible.
        clientes[cantidadClientes] = cliente;

        // Ahora hay un cliente más y la siguiente posición queda lista.
        cantidadClientes++;

        return true; // El registro se realizó correctamente.
    }

public Cliente getCliente(int indice) {
    // Devuelve el cliente guardado en una posición del arreglo.
    // Solo permitimos consultar posiciones ocupadas.
    if (indice < 0 || indice >= cantidadClientes) {
        return null;
    }

    return clientes[indice];
}

public boolean eliminarCliente(String numero) {
    // Reutilizamos la búsqueda que ya probamos.
    Cliente cliente = buscarCliente(numero);

    if (cliente == null) {
        return false; // No existe un cliente con ese teléfono.
    }

    // Buscamos la posición del objeto encontrado.
    for (int i = 0; i < cantidadClientes; i++) {

        // == comprueba que sea exactamente el mismo objeto.
        if (clientes[i] == cliente) {

            // Movemos los clientes posteriores una casilla
            // hacia la izquierda para cerrar el espacio vacío.
            for (int j = i; j < cantidadClientes - 1; j++) {
                clientes[j] = clientes[j + 1];
            }

            // Ahora tenemos un cliente menos.
            cantidadClientes--;

            // Limpiamos la última posición que estaba ocupada.
            // Tras mover los elementos, allí quedaba una referencia
            // que ya no debe formar parte del registro.
            clientes[cantidadClientes] = null;

            return true;
        }
    }

    return false;
}

public int getCantidadProductos() {
    // Indica cuántas posiciones del arreglo están ocupadas.
    return cantidadProductos;
}

public InventarioProductos getInventario(int indice) {
    // Permite consultar un registro por su posición.
    // Rechaza posiciones negativas o que no estén ocupadas.
    if (indice < 0 || indice >= cantidadProductos) {
        return null;
    }

    return inventario[indice];
}

public InventarioProductos buscarProducto(String nombre) {
    // Esta búsqueda se utilizará cuando el usuario escriba
    // el nombre de un producto en el menú.
    if (nombre == null || nombre.isBlank()) {
        return null;
    }

    String nombreBuscado = nombre.trim();

    for (int i = 0; i < cantidadProductos; i++) {
        // Comparamos los nombres sin distinguir mayúsculas
        // y quitando espacios de los extremos.
        if (inventario[i].getProducto().getNombre().trim()
                .equalsIgnoreCase(nombreBuscado)) {
            return inventario[i];
        }
    }

    return null; // No encontramos ese nombre.
}

public InventarioProductos buscarInventario(Producto producto) {
    // Esta búsqueda servirá para comprobar un producto del pedido.
    if (producto == null) {
        return null;
    }

    for (int i = 0; i < cantidadProductos; i++) {
        // == comprueba que sea exactamente el mismo objeto.
        // Un producto eliminado y creado nuevamente con el mismo
        // nombre NO debe confundirse con el producto del pedido.
        if (inventario[i].getProducto() == producto) {
            return inventario[i];
        }
    }

    return null;
}

public boolean registrarProducto(Producto producto, int cantidadInicial) {
    // Debe existir un producto y sus existencias no pueden ser negativas.
    if (producto == null || cantidadInicial < 0) {
        return false;
    }

    // Evitamos escribir fuera del arreglo cuando esté lleno.
    if (cantidadProductos >= inventario.length) {
        return false;
    }

    // Conservamos la regla actual: no repetir nombres de productos.
    if (buscarProducto(producto.getNombre()) != null) {
        return false;
    }

    // Creamos el registro de inventario usando el producto recibido.
    // No estamos creando otro Producto.
    inventario[cantidadProductos] =
            new InventarioProductos(producto, cantidadInicial);

    cantidadProductos++;
    return true;
}

public boolean eliminarProducto(String nombre) {
    // Elimina el registro del catálogo.
    // Para restar algunas unidades se seguirá usando restarStock().
    InventarioProductos registro = buscarProducto(nombre);

    if (registro == null) {
        return false;
    }

    for (int i = 0; i < cantidadProductos; i++) {
        if (inventario[i] == registro) {

            // Desplazamos los registros posteriores una posición
            // hacia la izquierda para cerrar el espacio.
            for (int j = i; j < cantidadProductos - 1; j++) {
                inventario[j] = inventario[j + 1];
            }

            // Liberamos también las posiciones que mostraban este producto.
            for (int fila = 0; fila < estanteria.getFilas(); fila++) {
                for (int columna = 0; columna < estanteria.getColumnas(); columna++) {
                    if (estanteria.consultarPosicion(fila, columna) == registro.getProducto()) {
                        estanteria.retirarProducto(fila, columna);
                    }
                }
            }
            cantidadProductos--;

            // Limpiamos la posición que dejó de estar ocupada.
            inventario[cantidadProductos] = null;

            return true;
        }
    }

    return false;
}

//comprueba si ya existe otro producto con el mismo codigo
public boolean existeCodigo(String codigo, Producto ignorar) {
    if (codigo == null || codigo.isBlank() || codigo.trim().equalsIgnoreCase("N/A")) {
        return false;
    }
    String buscado = codigo.trim();
    for (int i = 0; i < cantidadProductos; i++) {
        Producto p = inventario[i].getProducto();
        if (p != ignorar && p.getCodigo().trim().equalsIgnoreCase(buscado)) {
            return true;
        }
    }
    return false;
}

// Al sumar existencias de un producto con receta, verifica y descuenta los ingredientes de InventarioPrimo
//devuelve null si todo salio bien, o el mensaje con los ingredientes faltantes si no alcanza
public String producirYAgregarInventario(InventarioProductos registro, int cantidadAProducir) {
    Producto prod = registro.getProducto();
    modelo.Receta receta = prod.getReceta();
    if (receta != null && !receta.estaVacia()) {
        StringBuilder faltantes = new StringBuilder();
        java.text.DecimalFormat df = new java.text.DecimalFormat("#,##0.##");
        for (java.util.Map.Entry<String, Double> entry : receta.getIngredientesBase().entrySet()) {
            String nombreMat = entry.getKey();
            double requeridoTotal = entry.getValue() * cantidadAProducir;
            modelo.MaterialPrimo mat = inventarioPrimo.buscarPorNombre(nombreMat);
            if (mat == null) {
                faltantes.append("- ").append(nombreMat).append(": falta ").append(df.format(requeridoTotal)).append(" (no registrado)\n");
            } else if (mat.getCantidadBase() + 1e-6 < requeridoTotal) {
                double falta = requeridoTotal - mat.getCantidadBase();
                faltantes.append("- ").append(nombreMat).append(": faltan ").append(df.format(falta)).append(" ").append(mat.getUnidadBase()).append("\n");
            }
        }
        if (faltantes.length() > 0) {
            return "No alcanza el Inventario Primo para agregar " + cantidadAProducir + " unidades.\nIngredientes faltantes:\n" + faltantes;
        }
        try {
            for (java.util.Map.Entry<String, Double> entry : receta.getIngredientesBase().entrySet()) {
                modelo.MaterialPrimo mat = inventarioPrimo.buscarPorNombre(entry.getKey());
                mat.restarCantidad(entry.getValue() * cantidadAProducir, mat.getUnidadBase());
            }
        } catch (excepciones.CantidadInvalidaException ex) {
            return ex.getMessage();
        }
    }
    if (!registro.agregarStock(cantidadAProducir)) {
        return "No se pudo agregar al inventario.";
    }
    return null;
}
}