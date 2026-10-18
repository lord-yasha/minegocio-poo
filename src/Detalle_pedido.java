public class Detalle_pedido {
    // Atributos de la clase.
    private Producto producto;
    private int cantidad;

    // Constructor: guarda el producto y la cantidad del detalle.
    public Detalle_pedido(Producto producto, int cantidad) {
        this.producto = producto;
        this.cantidad = cantidad;
    }

    // Devuelve el producto asociado al detalle.
    public Producto getProducto() {
        return producto;
    }

    // Devuelve la cantidad de unidades.
    public int getCantidad() {
        return cantidad;
    }

    // Permite cambiar el producto del detalle.
    public void setProducto(Producto nuevoProducto) {
        this.producto = nuevoProducto;
    }

    // Permite cambiar la cantidad de unidades.
    public void setCantidad(int nuevaCantidad) {
        this.cantidad = nuevaCantidad;
    }

    // Calcula el subtotal con el precio actual y la cantidad actual.
    public long getSubtotal() {
        if (producto == null) {
            return 0;
        }

        // El precio es long, por lo que la multiplicación produce long.
        // No lo convertimos a int para evitar perder ese rango numérico.
        return producto.getPrecioPesos() * cantidad;
    }

    // Sobrescribe toString() para mostrar los datos del detalle.
    @Override
    public String toString() {
        return producto.getNombre() + "     "
                + cantidad + "     "
                + producto.getPrecioPesos() + "     "
                + getSubtotal();
    }
}