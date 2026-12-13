package modelo;
// Esta clase pertenece al paquete modelo.
public class Pedido {
    private final int numero;
    // Atributo: cada objeto Pedido tiene sus propios datos, private impide que se modifiquen los atributos desde otra clase, final indica que el número no cambia después de construir el pedido
    private Cliente cliente;
    // Cliente al que corresponde el pedido
    private Detalle_pedido detalle1;
    private Detalle_pedido detalle2;
    private Detalle_pedido detalle3;
    // Cada atributo guarda una referencia a un objeto Detalle_pedido, se dejan tres espacios como diseño de prototipo, un detalle puede representar varias unidades de un mismo producto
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
        this.detalle1 = null;
        this.detalle2 = null;
        this.detalle3 = null;
        // null significa que aún no hay un detalle en dicho espacio, java lo asigna por defecto, se escribe para referencia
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
    public Detalle_pedido getDetalle1() {
        return detalle1;
    }
    public Detalle_pedido getDetalle2() {
        return detalle2;
    }
    public Detalle_pedido getDetalle3() {
        return detalle3;
    }
    public Cliente getCliente() {
        return cliente;
        // Hace que se pueda consultar el cliente del pedido
    }

    // Estas son las operaciones
    public boolean agregarDetalle(Producto producto, int cantidad) {

        // if (pagado) {
            // no se puede agregar un detalle a un pedido ya pagado
            // return false;
        // }

        if (pagado || estado != 'c') {
    // Rechaza productos nuevos si el pedido ya está pagado
    // o si dejó de estar en curso.
            return false;
        }
        
        // agrega una línea al pedido y devuelve true si la agrega y false si no, también recibe un objeto producto ya existente y la cantidad solicitrada
        if (producto == null || cantidad <= 0) {
            // no se construye el detalle si falta el producto o la cantidad es errónea, se usa ||, si una condición es verdadera se rechaza
            return false;
        }

        if (detalle1 == null) {
            detalle1 = new Detalle_pedido(producto, cantidad);
            return true;
        } else if (detalle2 == null) {
            detalle2 = new Detalle_pedido(producto, cantidad);
            return true;
        } else if (detalle3 == null) {
            detalle3 = new Detalle_pedido(producto, cantidad);
            return true;
        } else {
            return false;
        }
        // se ocupan los tres espacios y no se sobreescribe ningún detalle
        
    }

    public long getCantidadSolicitada(Producto producto) {
        // cuenta cuantas unidades de un producto hay
        long cantidadTotal = 0;

        if (detalle1 != null && detalle1.getProducto() == producto) {
            // verifica que detalle existe luego verifica que contenga el mismo objeto producto
            cantidadTotal += detalle1.getCantidad();
        }
        if (detalle2 != null && detalle2.getProducto() == producto) {
            cantidadTotal += detalle2.getCantidad();
        }
        if (detalle3 != null && detalle3.getProducto() == producto) {
            cantidadTotal += detalle3.getCantidad();
        }
        return cantidadTotal;
        // Se usa == para comparar el mismo objeto producto recuperado del inventario
        // ej: si hay 10 unidades y el pedido ya tiene 3, solo deja añadir 7 más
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

        totalCobrado = total;
        pagado = true;
    }

    public boolean estaVacio() {
        // indica si el pedido no tiene ningún detalle, es solo consulta, no hace cambios
        return detalle1 == null && detalle2 == null && detalle3 == null;
        // devuelve true si los 3 espacios están vacíos, && indica que esas 3 condiciones deben cumplirse
    }

    public long calcularTotal() {

        if (pagado) {
            return totalCobrado;
            // si ya se pagó, conserva cuánto se cobró
        }

        long total = 0;
        if (detalle1 != null) {
            total += detalle1.getSubtotal();
        }
        if (detalle2 != null) {
            total += detalle2.getSubtotal();
        }
        if (detalle3 != null) {
            total += detalle3.getSubtotal();
        }
        // != null quiere decir que si hay un objeto, para no llamar métodos sobre null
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
        if (detalle1 != null) {
            texto += describirDetalle(detalle1);
        }
        if (detalle2 != null) {
            texto += describirDetalle(detalle2);
        }
        if (detalle3 != null) {
            texto += describirDetalle(detalle3);
        }
        return texto + "\nTotal: " + calcularTotal();
        // toString describe el objeto pero no imprime, solo devuelve un string, para imprimir se usaría println(pedido)
    }

}
