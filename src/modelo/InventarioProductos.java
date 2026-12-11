package modelo;
// Esta clase pertenece al paquete modelo.
public class InventarioProductos implements java.io.Serializable {
    private static final long serialVersionUID = 1L;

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
    public boolean agregarStock(int cantidad) {
        if (cantidad <= 0) {
            return false;
        }
        this.cantidadExistente = Math.addExact(cantidadExistente, cantidad);
        return true;
    }

    //restar stock
    public boolean restarStock(int cantidad) {
        if (cantidad <= 0) {
            return false;
        }
        if (cantidad > this.cantidadExistente) {
            return false;
        }
        this.cantidadExistente -= cantidad;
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
    public String consultarExistencias() {
        return "STOCK ACTUAL\nProducto: " + producto.getNombre() + " (Código: " + producto.getCodigo()
                + ")\nUnidades disponibles: " + cantidadExistente;
    }

    @Override
    public String toString() {
        return "Inventario:" +
                "producto: " + producto.getNombre() +
                ", existencias: " + cantidadExistente;
    }
}