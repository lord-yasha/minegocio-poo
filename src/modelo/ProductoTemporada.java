package modelo;
// Esta clase pertenece al paquete modelo.
public class ProductoTemporada extends Producto {

    // Atributo específico de la subclase
    private String epocaFestiva;
    private long descuentoPesos = 0;

    // Constructor que llama a super y asegura que sea considerado de temporada
    public ProductoTemporada(String nombre, String codigo, long precioPesos, String descripcion, String epocaFestiva) {
        super(nombre, codigo, precioPesos, descripcion, true); // esTemporada pasa como true por defecto
        this.epocaFestiva = (epocaFestiva == null || epocaFestiva.isBlank()) ? "N/A" : epocaFestiva.trim();
    }

    // Getters y setters específicos
    public String getEpocaFestiva() {
        return epocaFestiva;
    }

    public void setEpocaFestiva(String epocaFestiva) {
        this.epocaFestiva = (epocaFestiva == null || epocaFestiva.isBlank()) ? "N/A" : epocaFestiva.trim();
    }

    // Sobrescribe el método describir mostrando la festividad y disponibilidad limitada
    @Override
    public String describir() {
        return "=== PRODUCTO DE TEMPORADA ===\n" +
               "Nombre: " + getNombre() + "\n" +
               "Código: " + getCodigo() + "\n" +
               "Precio: $" + getPrecioPesos() + "\n" +
               "Época Festiva: " + epocaFestiva + "\n" +
               "Disponibilidad: Edición especial limitada por temporada.";
    }

    @Override
    public long getPrecioPesos() {
        long precioFinal = super.getPrecioPesos() - descuentoPesos;
        return Math.max(0, precioFinal); // Evita precios negativos
    }
}
