package modelo;
// Esta clase pertenece al paquete modelo.
public class Cliente implements java.io.Serializable {
    private static final long serialVersionUID = 1L;

        //atributos
    private String nombre;
    private String numero;
    private String personaRespaldo = "N/A";
    private String numeroRespaldo = "N/A";
    private Direccion direccion;
    //atributo para contar clientes
    private static int contadorClientes;
    
    //constructore sin direccion
    public Cliente(String nombre, String numero, String personaRespaldo, String numeroRespaldo){
        this.nombre = nombre;
        this.numero = numero;
        this.personaRespaldo = (personaRespaldo == null || personaRespaldo.trim().equals("")) ? "N/A" 
                                : personaRespaldo.trim();
        //se usara el .trim().equals para ahorrar casos de constructores donde n se pongan datos
        this.numeroRespaldo = (numeroRespaldo == null || numeroRespaldo.trim().equals("")) ? "N/A" 
                                : numeroRespaldo.trim();
        this.direccion = null;
        contadorClientes++;
    }
    //constructor con direccion
    public Cliente(String nombre, String numero, String personaRespaldo, String numeroRespaldo, Direccion direccion){
        this(nombre, numero, personaRespaldo, numeroRespaldo);
        //llamamos al anterior constructor
        if (direccion != null && !direccion.getLejos()) {
            this.direccion = direccion;
        } else {
            this.direccion = null; //si está lejos, la asignación se cancelarar
        }
    }
    
    //metodos get
    public String getNombre(){
        return this.nombre;
    }
    public String getNumero(){
        return this.numero;
    }
    public String getPersonaRespaldo(){
        return this.personaRespaldo;
    }
    public String getNumeroRespaldo(){
        return this.numeroRespaldo;
    }
    public Direccion getDireccion() {
        return direccion;
    }
    public static int getContadorClientes() {
        return contadorClientes;
    }
    //metodos set
    public void setNombre(String nuevoNombre){
        this.nombre = nuevoNombre;
    }
    public void setNumero(String nuevoNumero){
        this.numero = nuevoNumero;
    }
    public void setPersonaRespaldo(String nuevoPersonaRespaldo){
        this.personaRespaldo = nuevoPersonaRespaldo;
    }
    public void setNumeroRespaldo(String nuevoNumeroRespaldo){
        this.numeroRespaldo = nuevoNumeroRespaldo;
    }
    public void setDireccion(Direccion direccion) {
        if (direccion != null && !direccion.getLejos()) {
            this.direccion = direccion;
        } else {
            this.direccion = null;
        }
    }
    
    //esto sera temporal al no poder usar Array
    private Cliente siguiente;

        public Cliente getSiguiente() { return siguiente; }
        public void setSiguiente(Cliente siguiente) { this.siguiente = siguiente; }
        public static void restarContador() { contadorClientes--; }
    
    //toString
    @Override
        public String toString() {
            String texto = "Cliente: " + nombre + "\nNúmero: " + numero
            + "\nPersona de Respaldo: " + personaRespaldo
            + "\nNum. de Respaldo: " + numeroRespaldo;
        if (direccion != null) {
            texto += "\nDirección: " + direccion;
        }
        return texto;
    }
}