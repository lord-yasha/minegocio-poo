// Main contiene el punto de entrada del programa.
public class Main {

    public static void main(String[] args) {

        // Creamos un objeto Producto.
        // Los argumentos siguen el orden del constructor:
        // código, nombre, precio en pesos y unidades disponibles.
        Producto galleta = new Producto(
                "U01", "Galleta individual", 2000, 10);

        // Creamos OTRO objeto de la misma clase.
        // Tiene sus propios datos, independientes de los de galleta.
        Producto caja = new Producto(
                "C01", "Caja de cupcakes", 15000, 2);

        // Mostramos un título.
        System.out.println("CATALOGO DE PRUEBA");

        // Al recibir un objeto Producto, println utiliza su toString()
        // para obtener la descripción que debe mostrar.
        System.out.println(galleta);
        System.out.println(caja);

        // También podemos consultar un atributo mediante su getter.
        System.out.println(
                "Nombre del primer producto: " + galleta.getNombre());

        System.out.println(
                "Unidades de la caja: " + caja.getStock());
    
                // \n introduce un salto de línea para separar las pruebas.

        // Productos nuevos para hacer una prueba de Pedido.java
        Producto galletaPedido = new Producto(
        "PG01", "Galleta individual", 2000, 10);

        Producto cajaPedido = new Producto(
        "PC01", "Caja de cupcakes", 15000, 2);

        // Se crea el pedido vacío.
        Pedido pedidoPrueba = new Pedido(1);

        // Se agregan tres galletas y una caja.
        System.out.println("Agrego galletas? "
        + pedidoPrueba.agregarDetalle(galletaPedido, 3));

        System.out.println("Agrego caja? "
        + pedidoPrueba.agregarDetalle(cajaPedido, 1));

        // Muestra el pedido y consulta el total.
        System.out.println(pedidoPrueba);
        System.out.println("Total comprobado: $" + pedidoPrueba.calcularTotal());
        System.out.println("\nPRUEBAS DE OPERACIONES");

// La galleta comienza con 10 unidades.
// Consultar disponibilidad no debe descontar ninguna.
System.out.println("Hay 3 galletas? " + galleta.tieneStock(3));
System.out.println("Hay 20 galletas? " + galleta.tieneStock(20));
System.out.println("Stock tras consultar: " + galleta.getStock());

// Llegan 5 unidades: pasamos de 10 a 15.
boolean reposicionRealizada = galleta.reponer(5);
System.out.println("Repuso 5? " + reposicionRealizada);
System.out.println("Stock tras reponer: " + galleta.getStock());

// Intentamos una operación inválida.
// El método debe rechazarla y conservar las 15 unidades.
System.out.println("Repuso -2? " + galleta.reponer(-2));
System.out.println("Stock tras el rechazo: " + galleta.getStock());

// Probamos un precio válido y después uno inválido.
System.out.println("Cambio a $2500? " + galleta.cambiarPrecio(2500));
System.out.println("Cambio a $0? " + galleta.cambiarPrecio(0));

// El precio final debe ser 2500, porque el cambio a cero se rechazó.
System.out.println("Precio final: $" + galleta.getPrecioPesos());

// Modificar la galleta no debe cambiar el otro objeto.
System.out.println("Stock de la caja: " + caja.getStock());

            }
    
}   