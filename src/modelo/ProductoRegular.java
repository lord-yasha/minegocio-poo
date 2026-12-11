package modelo;
// Esta clase pertenece al paquete modelo.
public class ProductoRegular extends Producto {
    private static final long serialVersionUID = 1L;


    // Constructor que reutiliza el constructor de la clase padre mediante super
    public ProductoRegular(String nombre, String codigo, long precioPesos, String descripcion, boolean esTemporada) {
        super(nombre, codigo, precioPesos, descripcion, esTemporada);
    }

    // Sobrescribe el método describir para mostrar información de presentación regular
    @Override
    public String describir() {
        return "=== PRODUCTO REGULAR (VITRINA) ===\n" +
               "Nombre: " + getNombre() + "\n" +
               "Código: " + getCodigo() + "\n" +
               "Precio: $" + getPrecioPesos() + "\n" +
               "Descripción: " + getDescripcion() + "\n" +
               "Disponibilidad: Producto de línea permanente, disponible todo el año.";
    }

    @Override
    public long getPrecioPesos() {
        return super.getPrecioPesos();
    }
}


    
