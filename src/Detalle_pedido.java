public class Detalle_pedido {
    //Atributos de la clase
    private Producto producto;
    private int cantidad;
    private int subtotal= cantidad* (int)producto.getPrecioPesos();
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
    public int getSubtotal(){
        return subtotal;
    }

}
