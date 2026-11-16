package servicio;

import modelo.Cliente;

public class Negocio {

    // Arreglo con espacio para guardar referencias a 100 clientes.
    // Al crearlo, todas sus posiciones contienen null.
    // Esto NO crea 100 objetos Cliente.
    private final Cliente[] clientes = new Cliente[100];

    // Indica cuántas posiciones del arreglo estamos utilizando.
    // También señala dónde guardaremos el siguiente cliente.
    private int cantidadClientes = 0;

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

}