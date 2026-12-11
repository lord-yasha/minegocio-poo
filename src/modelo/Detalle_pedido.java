package modelo;
// Esta clase pertenece al paquete modelo.
public class Detalle_pedido implements java.io.Serializable {
    private static final long serialVersionUID = 1L;

    //Atributos de la clase
    private Producto producto;
    private int cantidad;
    private boolean cobrado;
    private long precioCobrado;
    //Constructor
    public Detalle_pedido(Producto producto, int cantidad){
        if (producto == null || cantidad <= 0) {
            throw new IllegalArgumentException("El detalle requiere un producto y una cantidad positiva.");
        }
        this.producto= producto;
        this.cantidad= cantidad;
    }
    //getters
    public Producto getProducto(){
        return producto;
    }
    public int getCantidad(){
        return cantidad;
    }
    //setter
    public void setProducto(Producto nuevoProducto){
        if (cobrado || nuevoProducto == null) {
            throw new IllegalArgumentException("No se puede cambiar el producto.");
        }
        this.producto = nuevoProducto;
    }
    public void setCantidad(int nuevaCantidad){
        if (cobrado || nuevaCantidad <= 0) {
            throw new IllegalArgumentException("No se puede cambiar la cantidad.");
        }
        this.cantidad = nuevaCantidad;
    }
    // Al cobrar guardamos el precio para poder consultar la venta después.
    void confirmarPrecio() {
        precioCobrado = getPrecioUnitario();
        cobrado = true;
    }

    public long getPrecioUnitario() {
        return cobrado ? precioCobrado : producto.getPrecioPesos();
    }

    public long getSubtotal() {
        return Math.multiplyExact(getPrecioUnitario(), cantidad);
    }

    //toString
    @Override
    public String toString(){
        return producto.getNombre() + "     " + cantidad + "     " + getPrecioUnitario() + "     " + getSubtotal();
        }
}
