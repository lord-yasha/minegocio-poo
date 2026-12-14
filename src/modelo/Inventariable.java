package modelo;

// puede ser gestionado y consultado en un inventario (productos y materia prima).
public interface Inventariable {

    String getNombre();

    //devuelve un resumen corto del elemento para mostrar en consultas.
    String getResumenInventario();
}