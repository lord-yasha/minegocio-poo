package modelo;
// Esta clase pertenece al paquete modelo.
public class ProductoPersonalizado extends Producto {
    private static final long serialVersionUID = 1L;


    // Atributo específico para las notas de personalización del cliente
    private String especificacionesCliente;
    private long recargoPesos;

    // Constructor que llama al padre con super
    public ProductoPersonalizado(String nombre, String codigo, long precioPesos, String descripcion, boolean esTemporada, String especificacionesCliente) {
        this(nombre, codigo, precioPesos, descripcion, esTemporada, especificacionesCliente, 0);
    }

    public ProductoPersonalizado(String nombre, String codigo, long precioPesos, String descripcion, boolean esTemporada, String especificacionesCliente, long recargoPesos) {
        super(nombre, codigo, precioPesos, descripcion, esTemporada);
        if (recargoPesos < 0) {
            throw new IllegalArgumentException("El ajuste de precio no puede ser negativo.");
        }
        Math.addExact(precioPesos, recargoPesos);
        this.recargoPesos = recargoPesos;
        this.especificacionesCliente = (especificacionesCliente == null || especificacionesCliente.isBlank()) 
                                        ? "Sin requerimientos especiales" : especificacionesCliente.trim();
    }

    // Getters y setters específicos
    public String getEspecificacionesCliente() {
        return especificacionesCliente;
    }

    public void setEspecificacionesCliente(String especificacionesCliente) {
        this.especificacionesCliente = (especificacionesCliente == null || especificacionesCliente.isBlank()) 
                                        ? "Sin requerimientos especiales" : especificacionesCliente.trim();
    }

    // Sobrescribe el método describir mostrando detalles de la personalización
    @Override
    public String describir() {
        return "=== PRODUCTO PERSONALIZADO ===\n" +
               "Nombre: " + getNombre() + "\n" +
               "Código: " + getCodigo() + "\n" +
               "Precio: $" + getPrecioPesos() + "\n" +
               "Especificaciones del cliente: " + especificacionesCliente + "\n" +
               "Estado: Elaboración exclusiva sobre pedido.";
    }

    @Override
    public void setPrecioPesos(long precioPesos) {
        Math.addExact(precioPesos, recargoPesos);
        super.setPrecioPesos(precioPesos);
    }

    @Override
    public long getPrecioPesos() {
        try {
            return Math.addExact(super.getPrecioPesos(), recargoPesos);
        } catch (ArithmeticException e) {
            throw new ArithmeticException("Desbordamiento numérico al calcular el precio con recargo.");
        }
    }
}
