public class Detalle_pedido {
    //Atributos de la clase
    private Producto producto;
    private int cantidad;
    private long subtotal;
    //private int subtotal= cantidad* (int)producto.getPrecioPesos();
    //Constructor
    public Detalle_pedido(Producto producto, int cantidad){
        this.producto= producto;
        this.cantidad= cantidad;
        this.subtotal= cantidad * producto.getPrecioPesos();
        // Calcula después de asignar el producto y la cantidad, el precio devuelve long, por lo que no se convierte a int
    }
    //getters
    public Producto getProducto(){
        return producto;
    }
    public int getCantidad(){
        return cantidad;
    }
    public long getSubtotal(){
    //public int getSubtotal(){
        return subtotal;
    }

}
