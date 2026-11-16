package modelo;
// Esta clase pertenece al paquete modelo.
public class Producto {
    //atributos
    private String codigo = "N/A";
    private String nombre;
    private long precioPesos;
    private String descripcion = "N/A";
    private boolean esTemporada = false; 

    //constructor
    public Producto(String nombre, String codigo, long precioPesos, String descripcion, boolean esTemporada) {
        //validaciones de código y nombre usando isBlank()
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del producto no puede estar vacío.");
        }
        if (precioPesos < 0) {
            throw new IllegalArgumentException("El precio del producto no puede ser negativo.");
        }
        this.codigo = (codigo == null || codigo.trim().equals("")) ? "N/A" : codigo.trim();
        this.nombre = nombre;
        this.precioPesos = precioPesos;
        this.descripcion = descripcion;
        this.esTemporada = esTemporada;
    }

    //getters
    public String getCodigo() {
        return codigo;
    }
    public String getNombre() {
        return nombre;
    }
    public long getPrecioPesos() {
        return precioPesos;
    }
    public String getDescripcion() {
        return descripcion;
    }
    public boolean isEsTemporada() {
        return esTemporada;
    }

    //setters
    public void setCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El código del producto no puede estar vacío.");
        }
        this.codigo = codigo;
    }
    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del producto no puede estar vacío.");
        }
        this.nombre = nombre;
    }
    public void setPrecioPesos(long precioPesos) {
        if (precioPesos < 0) {
            throw new IllegalArgumentException("El precio del producto no puede ser negativo.");
        }
        this.precioPesos = precioPesos;
    }
    public void setDescripcion(String descripcion) {
        this.descripcion = (descripcion == null || descripcion.trim().equals("")) ? "N/A" : descripcion.trim();
    }
    public void setEsTemporada(boolean esTemporada) {
        this.esTemporada = esTemporada;
    }

    //to string
    @Override
    public String toString() {
        return "Producto: " + nombre +
                "\nprecio: " + precioPesos +
                "\ncódigo:'" + codigo +
                "\ndescripción del producto:'" + descripcion +
                "\nesTemporada=" + Boolean.toString(esTemporada);
    }
}

    // Método para describir el producto (puede ser sobrescrito por las subclases)
    public String describir() {
        return "Producto: " + nombre +
                "\nPrecio: " + precioPesos +
                "\nCódigo: " + codigo +
                "\nDescripción: " + descripcion;
    }
