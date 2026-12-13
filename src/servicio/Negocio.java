package servicio;

import modelo.Cliente;

import modelo.InventarioProductos;
import modelo.Producto;

public class Negocio {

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

            cantidadProductos--;

            // Limpiamos la posición que dejó de estar ocupada.
            inventario[cantidadProductos] = null;

            return true;
        }
    }

    return false;
}

}