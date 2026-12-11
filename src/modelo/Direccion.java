package modelo;
// Esta clase pertenece al paquete modelo.
public class Direccion implements java.io.Serializable {
    private static final long serialVersionUID = 1L;

    
    //atributos
    private String direccion;
    private String indicaciones;
    private boolean lejos;
    
    //constructor
    public Direccion( boolean lejos, String direccion, String indicaciones){
        this.direccion = direccion;
        this.indicaciones = indicaciones;
        this.lejos = lejos;
    }
    public Direccion(boolean lejos, String direccion) {
        this(lejos, direccion, "N/A");
    }

    //metodos get 
    public String getDireccion() {
        return direccion;
    }
    public String getIndicaciones() {
        return indicaciones;
    }
    public boolean getLejos() {
        return lejos;
    }
    
    //metodos set
    public void setDireccion(String newDireccion) {
        this.direccion = newDireccion;
    }
    public void setIndicaciones(String newIndicaciones) {
        this.indicaciones = newIndicaciones;
    }
    public void setLejos(boolean newLejos) {
        this.lejos = newLejos;
    }
    
    //toString
    @Override
    public String toString(){
        return direccion + "\nIndicaciones: " + indicaciones
                + "\nCobertura: " + (lejos ? "fuera de cobertura" : "dentro de cobertura");
    }
}