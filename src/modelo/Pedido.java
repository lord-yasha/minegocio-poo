package modelo;
// Esta clase pertenece al paquete modelo.
public class Pedido implements java.io.Serializable {
    private static final long serialVersionUID = 1L;

    private final int numero;
    // Atributo: cada objeto Pedido tiene sus propios datos, private impide que se modifiquen los atributos desde otra clase, final indica que el número no cambia después de construir el pedido
    private Cliente cliente;
    // Cliente al que corresponde el pedido
    // Solo recorremos las líneas ocupadas del arreglo.
    private final Detalle_pedido[] detalles = new Detalle_pedido[100];
    private int cantidadDetalles;
    private boolean pagado = false;
    // todo pedido nuevo comienza sin pagar
    private long totalCobrado = 0;
    // guarda cuanto se cobró
    private char estado = 'c';
    // estado del pedido: c es en curso, e, es entregado, x es cancelado, todo pedido nuevo empieza como en curso
    public Pedido(int numero) {
        // Este es el constructor
        if (numero <= 0) {
            // número arranca desde uno porque no puede haber pedidos negativos
            throw new IllegalArgumentException("El número del pedido debe ser mayor que cero.");
        }
        this.numero = numero;
        // este this es el atributo, número es el parámetro recibido
    }
    public Pedido(int numero, Cliente cliente) {
        // crea el pedido del cliente
        this(numero);
        // reutiliza el constructor existente
        if (cliente == null) {
            // este constructor requiere un cliente
            throw new IllegalArgumentException("El pedido debe tener un cliente destino.");
        }
        this.cliente = cliente;
        // guarda la referencia al cliente recibido
    }
    // estos de abajo son los getters, permiten consultar datos desde otras clases
    public int getNumero() {
        return numero;
    }
    public int getCantidadDetalles() {
        return cantidadDetalles;
    }

    public Detalle_pedido getDetalle(int indice) {
        if (indice < 0 || indice >= cantidadDetalles) {
            return null;
        }
        return detalles[indice];
    }

    public Detalle_pedido getDetalle1() {
        return getDetalle(0);
    }
    public Detalle_pedido getDetalle2() {
        return getDetalle(1);
    }
    public Detalle_pedido getDetalle3() {
        return getDetalle(2);
    }
    public Cliente getCliente() {
        return cliente;
        // Hace que se pueda consultar el cliente del pedido
    }

    // Estas son las operaciones
    public boolean agregarDetalle(Producto producto, int cantidad) {

        if (pagado || estado != 'c' || producto == null || cantidad <= 0
                || cantidadDetalles == detalles.length) {
            return false;
        }

        Detalle_pedido detalle = new Detalle_pedido(producto, cantidad);
        // Comprobamos que la cuenta se pueda representar antes de guardar la línea.
        Math.addExact(calcularTotal(), detalle.getSubtotal());
        detalles[cantidadDetalles] = detalle;
        cantidadDetalles++;
        return true;
    }

    public long getCantidadSolicitada(Producto producto) {
        long unidades = 0;
        for (int i = 0; i < cantidadDetalles; i++) {
            if (detalles[i].getProducto() == producto) {
                unidades += detalles[i].getCantidad();
            }
        }
        return unidades;
    }

    public boolean isPagado() {
        // consulta si el pedido ya fue pagado
        return pagado;
    }

    public char getEstado() {
    // Devuelve la letra que representa el estado actual:
    // 'c': en curso, 'e': entregado, 'x': cancelado.
    return estado;
}

public boolean entregar() {
    // Solo permitimos entregar un pedido en curso y pagado.
    // estado != 'c' significa: no está en curso.
    // !pagado significa: todavía no está pagado.
    // || significa: basta con que una condición sea verdadera para rechazar la operación.
    if (estado != 'c' || !pagado) {
        return false;
    }

    // Si pasó la comprobación, registramos la entrega.
    estado = 'e';

    // Avisamos a quien llamó al método que la operación funcionó.
    return true;
}

public boolean cancelar() {
    // Solo permitimos cancelar pedidos en curso y sin pagar.
    // Una venta pagada necesitaría un proceso de devolución que todavía no hemos implementado.
    if (estado != 'c' || pagado) {
        return false;
    }

    estado = 'x';

    // No modificamos el inventario: añadir productos al pedido no descuenta existencias; el descuento ocurre únicamente al cobrar.
    return true;
}

    public void marcarPagado(long total) {
        // caja usa este método despues de comprobar el cobro
        // marca el pedido como pagado y guarda cuánto se cobró
        if (pagado) {
            
            return;
        }

        if (estado != 'c' || estaVacio() || total != calcularTotal()) {
            throw new IllegalArgumentException("El pedido no se puede marcar como pagado.");
        }
        for (int i = 0; i < cantidadDetalles; i++) {
            // Guardamos el precio de cada línea para que una venta cobrada conserve sus subtotales.
            detalles[i].confirmarPrecio();
        }
        totalCobrado = total;
        pagado = true;
    }

    public boolean estaVacio() {
        // indica si el pedido no tiene ningún detalle, es solo consulta, no hace cambios
        return cantidadDetalles == 0;
        // devuelve true si los 3 espacios están vacíos, && indica que esas 3 condiciones deben cumplirse
    }

    public long calcularTotal() {

        if (pagado) {
            return totalCobrado;
            // si ya se pagó, conserva cuánto se cobró
        }

        long total = 0;
        for (int i = 0; i < cantidadDetalles; i++) {
            total = Math.addExact(total, detalles[i].getSubtotal());
        }
        return total;
        // un pedido vacío retorna cero porque no se sumó ningún subtotal
    }

    private String describirDetalle(Detalle_pedido detalle) {
        return "\n- " + detalle.getProducto().getNombre()
                + " - Cantidad: " + detalle.getCantidad()
                + " - Subtotal: " + detalle.getSubtotal();
        }

    @Override
    // override indica que este método sobreescribe el toString heredado
    public String toString() {
        String texto = "Pedido #" + numero;
        for (int i = 0; i < cantidadDetalles; i++) {
            texto += describirDetalle(detalles[i]);
        }
        return texto + "\nTotal: " + calcularTotal();
        // toString describe el objeto pero no imprime, solo devuelve un string, para imprimir se usaría println(pedido)
    }

}
