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
    // negocio: administra los registros del arreglo de inventario.
    // recibido: el dinero entregado por el cliente.
    //
    // Devuelve true si se cobra o false si no se puede cobrar.
    public boolean cobrar(Pedido pedido, Negocio negocio,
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
                    pedido.getDetalle1(), pedido, negocio);

            total = Math.addExact(total,
                    validarDetalle(pedido.getDetalle2(), pedido, negocio));

            total = Math.addExact(total,
                    validarDetalle(pedido.getDetalle3(), pedido, negocio));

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

        // Ya se validaron todos los detalles y el dinero recibido.
        for (int i = 0; i < negocio.getCantidadProductos(); i++) {
            InventarioProductos actual = negocio.getInventario(i);
            // Suma las unidades de este producto en los tres detalles.
            long unidades = pedido.getCantidadSolicitada(actual.getProducto());
            if (unidades > 0) {
                // Se descuenta una sola vez por producto, aunque aparezca repetido.
                actual.restarStock((int) unidades);
            }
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
                                Negocio negocio) {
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

        // Busca el mismo objeto, no otro producto con un nombre parecido.
        InventarioProductos actual = negocio.buscarInventario(producto);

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