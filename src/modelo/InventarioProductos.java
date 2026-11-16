package modelo;
// Esta clase pertenece al paquete modelo.
public class InventarioProductos {
    //atributos
    private Producto producto;
    private int cantidadExistente;

    //constructor
    public InventarioProductos(Producto producto, int cantidadInicial) {
        if (producto == null) {
            throw new IllegalArgumentException("El producto no puede ser nulo.");
        }
        if (cantidadInicial < 0) {
            throw new IllegalArgumentException("La cantidad inicial no puede ser negativa.");
        }
        this.producto = producto;
        this.cantidadExistente = cantidadInicial;
    }

    //metodos
    //agregar stock
    public void agregarStock(int cantidad) {
        if (cantidad <= 0) {
            System.out.println("La cantidad a agregar debe ser mayor a 0.");
            return;
        }
        this.cantidadExistente += cantidad;
        System.out.println("Se agregaron " + cantidad + " unidades de " + producto.getNombre() + " al inventario.");
    }

    //restar stock
    public boolean restarStock(int cantidad) {
        if (cantidad <= 0) {
            System.out.println("La cantidad a restar debe ser mayor a 0.");
            return false;
        }
        if (cantidad > this.cantidadExistente) {
            System.out.println("No hay suficiente stock. Stock actual de " + producto.getNombre() + ": " + this.cantidadExistente);
            return false;
        }
        this.cantidadExistente -= cantidad;
        System.out.println("Se restaron " + cantidad + " unidades de " + producto.getNombre() + " del inventario.");
        return true;
    }

    //getters
    public int getCantidadExistente() {
        return cantidadExistente;
    }
    public Producto getProducto() {
        return producto;
    }

    //Consultar existencias
    public void consultarExistencias() {
        System.out.println("STOCK ACTUAL");
        System.out.println("Producto: " + producto.getNombre() + " (Código: " + producto.getCodigo() + ")");
        System.out.println("Unidades disponibles: " + cantidadExistente);
    }
    
    //temporal antes de array
    private InventarioProductos siguiente;

        public InventarioProductos getSiguiente() { return siguiente; }
        public void setSiguiente(InventarioProductos siguiente) { this.siguiente = siguiente; }
        
    @Override
    public String toString() {
        return "Inventario:" +
                "producto: " + producto.getNombre() +
                ", existencias: " + cantidadExistente;
    }
}