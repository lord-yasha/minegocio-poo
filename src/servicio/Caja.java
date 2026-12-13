package servicio;
// Esta clase pertenece al paquete de operaciones del negocio.

// Caja utiliza estas clases, que ahora están en otro paquete.
import modelo.Detalle_pedido;
import modelo.InventarioProductos;
import modelo.Pedido;
import modelo.Producto;

public class Caja implements java.io.Serializable {
    private static final long serialVersionUID = 1L;


    private long totalVentas = 0;
    // guarda el dinero recibido de las ventas. no incluye las vueltas al cliente

    private String mensaje = "";

    public String getMensaje() {
        return mensaje;
    }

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

        if (negocio == null || pedido == null || pedido.estaVacio()) {
            // si no existe pedido, || evita llamar a estaVacio() sobre null
            mensaje = "Debe existir un pedido con productos.";
            return false;
        }

        if (pedido.getEstado() != 'c') {
        // Solo se cobra si el pedido está en curso.
        // Si fue entregado o cancelado, rechazamos la operación.
            mensaje = "No se puede cobrar un pedido entregado o cancelado.";
            return false;
        }

        if (pedido.isPagado()) {
            // evita que se cobre doble y se descuenten existencias doble
            mensaje = "Este pedido ya fue pagado.";
            return false;
        }

        long total;
        long nuevasVentas;

        try {
            for (int i = 0; i < pedido.getCantidadDetalles(); i++) {
                validarDetalle(pedido.getDetalle(i), pedido, negocio);
            }
            total = pedido.calcularTotal();
            nuevasVentas = Math.addExact(totalVentas, total);
            // calcula cuanto lleva vendido, no modifica todavía el atributo totalVentas

        } catch (IllegalArgumentException | ArithmeticException error) {
            mensaje = "No se pudo cobrar: " + error.getMessage();
            // detecta problemas de validación o desbordamiento numérico, aún no afecta inventario
            return false;
        }

        if (recibido < total) {
            // si el dinero recibido es insuficiente, no se cobra y no se descuentan existencias, también evita cantidades negativas
            mensaje = "Dinero insuficiente. Total a pagar: " + total;
            return false;
        }

        // Ya se validaron todos los detalles y el dinero recibido.
        for (int i = 0; i < negocio.getCantidadProductos(); i++) {
            InventarioProductos actual = negocio.getInventario(i);
            // Suma las unidades de este producto en todos los detalles.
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

        mensaje = "Pago registrado. Pedido #" + pedido.getNumero()
                + "\nTotal: " + total + "\nRecibido: " + recibido + "\nCambio: " + (recibido - total);
        return true;
    }

    private void validarDetalle(Detalle_pedido detalle, Pedido pedido,
                                Negocio negocio) {
        // este método solo se utiliza dentro de Caja, comprueba un detalle antes del cobro

        if (detalle == null) {
            // si el detalle es null, no hay producto ni cantidad, no se cobra nada
            return;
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

    }
}
