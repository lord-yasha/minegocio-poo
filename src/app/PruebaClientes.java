package app;

import modelo.Cliente;
import servicio.Negocio;

public class PruebaClientes {

    public static void main(String[] args) {

        // Creamos un negocio con su arreglo de clientes vacío.
        Negocio negocio = new Negocio();

        // Creamos dos clientes.
        // Los últimos dos argumentos son los datos de respaldo:
        // los dejamos vacíos porque son opcionales.
        Cliente juan = new Cliente("Juan", "123456", "", "");
        Cliente ana = new Cliente("Ana", "789012", "", "");

        // Crear un objeto Cliente no lo registra automáticamente.
        // Por eso el contador del negocio todavía debe ser cero.
        System.out.println(
                "Clientes iniciales: " + negocio.getCantidadClientes());

        // Registramos los objetos en el arreglo.
        // Cada operación debe devolver true.
        System.out.println(
                "Registrar Juan: " + negocio.registrarCliente(juan));

        System.out.println(
                "Registrar Ana: " + negocio.registrarCliente(ana));

        // Intentamos registrar otro cliente con el teléfono de Juan.
        Cliente repetido = new Cliente("Pedro", "123456", "", "");

        // Debe devolver false y conservar los dos clientes anteriores.
        System.out.println(
                "Registrar teléfono repetido: "
                + negocio.registrarCliente(repetido));

        // También debe rechazar una referencia vacía.
        System.out.println(
                "Registrar null: " + negocio.registrarCliente(null));

        // Buscamos a Juan con espacios alrededor del teléfono.
        // buscarCliente utiliza trim() para quitarlos.
        Cliente encontrado = negocio.buscarCliente(" 123456 ");

        // Comprobamos que exista antes de consultar su nombre.
        // Así evitamos llamar a getNombre() sobre null.
        if (encontrado != null) {
            System.out.println("Cliente encontrado: " + encontrado.getNombre());
        } else {
            System.out.println("ERROR: no se encontró a Juan.");
        }

        // Un teléfono inexistente debe producir null.
        System.out.println(
                "Teléfono inexistente devuelve null: "
                + (negocio.buscarCliente("999999") == null));

        // Solo Juan y Ana fueron registrados correctamente.
        System.out.println(
                "Clientes finales: " + negocio.getCantidadClientes());
    }
}