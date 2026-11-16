package servicio;
// Esta clase pertenece al paquete de operaciones del negocio.

// Caja utiliza estas clases, que ahora están en otro paquete.
import modelo.Detalle_pedido;
import modelo.InventarioProductos;
import modelo.Pedido;
import modelo.Producto;

public class Caja {

    private long totalVentas = 0;
    // guarda el dinero recibido de las ventas. no incluye las vueltas al cliente

    public long getTotalVentas() {
        // consilta las ventas desde Main.java
        return totalVentas;
    }

    // Recibe:
    // pedido: el pedido que queremos cobrar.
    // primero: el primer registro de la lista de inventario.
    // recibido: el dinero entregado por el cliente.
    //
    // Devuelve true si se cobra o false si no se puede cobrar.
    public boolean cobrar(Pedido pedido, InventarioProductos primero,
                          long recibido) {

        if (pedido == null || pedido.estaVacio()) {
            // si no existe pedido, || evita llamar a estaVacio() sobre null
            System.out.println("Debe existir un pedido con productos.");
            return false;
        }

        if (pedido.getEstado() != 'c') {
        // Solo se cobra si el pedido está en curso.
        // Si fue entregado o cancelado, rechazamos la operación.
            System.out.println("No se puede cobrar un pedido entregado o cancelado.");
            return false;
        }

        if (pedido.isPagado()) {
            // evita que se cobre doble y se descuenten existencias doble
            System.out.println("Este pedido ya fue pagado.");
            return false;
        }

        long total;
        long nuevasVentas;

        try {
            total = validarDetalle(
                // comprueba los 3 detalles antes de modificar el inventario, los espacios vacío apórtan cero
                    pedido.getDetalle1(), pedido, primero);

            total = Math.addExact(total,
                    validarDetalle(pedido.getDetalle2(), pedido, primero));

            total = Math.addExact(total,
                    validarDetalle(pedido.getDetalle3(), pedido, primero));

            nuevasVentas = Math.addExact(totalVentas, total);
            // calcula cuanto lleva vendido, no modifica todavía el atributo totalVentas

        } catch (IllegalArgumentException | ArithmeticException error) {
            System.out.println("No se pudo cobrar: " + error.getMessage());
            // detecta problemas de validación o desbordamiento numérico, aún no afecta inventario
            return false;
        }

        if (recibido < total) {
            // si el dinero recibido es insuficiente, no se cobra y no se descuentan existencias, también evita cantidades negativas
            System.out.println(
                    "Dinero insuficiente. Total a pagar: " + total);
            return false;
        }

        InventarioProductos actual = primero;
        // comprueba productos y dinero recibido y descuenta los productos del inventario

        while (actual != null) {
            long unidades =
                    pedido.getCantidadSolicitada(actual.getProducto());
                    // suma las unidades del producto en todo el pedido

            if (unidades > 0) {
                actual.restarStock((int) unidades);
                // se comprueba que el producto existe en el inventario y se descuentan las unidades vendidas
            }

            actual = actual.getSiguiente();
            // sigue con el siguiente producto en la lista de inventario
        }

        pedido.marcarPagado(total);
        // marca el pedido y guarda la cantidad cobrada

        totalVentas = nuevasVentas;
        // actualiza el total de ventas

        System.out.println("Pago registrado. Pedido #" + pedido.getNumero());
        // muestra el resumen del pago
        System.out.println("Total: " + total);
        System.out.println("Recibido: " + recibido);
        System.out.println("Cambio: " + (recibido - total));

        return true;
    }

    private long validarDetalle(Detalle_pedido detalle, Pedido pedido,
                                InventarioProductos primero) {
        // este método solo se utiliza dentro de Caja, comprueba un detalle y devuelve el subtiotal

        if (detalle == null) {
            // si el detalle es null, no hay producto ni cantidad, no se cobra nada
            return 0;
        }

        Producto producto = detalle.getProducto();

        if (producto == null || detalle.getCantidad() <= 0) {
            // verifica que el detalle tenga producto y cantidad válidas
            throw new IllegalArgumentException(
                    "Hay un detalle inválido.");
        }

        InventarioProductos actual = primero;
        // busca el mismo objeto producto en el inventario y detecta si fue eliminado después de añadirlo al pedido

        while (actual != null && actual.getProducto() != producto) {
            actual = actual.getSiguiente();
        }

        if (actual == null) {
            throw new IllegalArgumentException(
                    "Producto fuera del inventario: "
                    + producto.getNombre());
        }

        if (pedido.getCantidadSolicitada(producto)
                > actual.getCantidadExistente()) {
            // revisa que el pedido no pida más unidades de las que hay en el inventario, si se vendieron antes de cobrar, no se puede cobrar

            throw new IllegalArgumentException(
                    "Stock insuficiente: " + producto.getNombre());
        }

        return Math.multiplyExact(
                producto.getPrecioPesos(),
                (long) detalle.getCantidad());
                // calcula el precio de acuerdo a la cantidad, multiplyExact detecta si el resultado cabe en una variable tipo long
    }
}