package modelo;
// Esta clase pertenece al paquete modelo.
public class Detalle_pedido {
    //Atributos de la clase
    private Producto producto;
    private int cantidad;
    //Constructor
    public Detalle_pedido(Producto producto, int cantidad){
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
        this.producto = nuevoProducto;
    }
    public void setCantidad(int nuevaCantidad){
        this.cantidad = nuevaCantidad;
    }
    //metodo para subtotal
    // public int getSubtotal() {
        // if (producto == null) {
            // return 0;
        // }
        // return (int) producto.getPrecioPesos() * cantidad;
    // }
    public long getSubtotal() {
        if (producto == null) {
            return 0;
        }
        return (long) producto.getPrecioPesos() * cantidad;
        // mantiene el tipo long del precio em la multiplicación
    }
    //toString
    @Override
    public String toString(){
        return producto.getNombre() + "     " + cantidad + "     " + producto.getPrecioPesos() + "     " + getSubtotal();
        }
}
