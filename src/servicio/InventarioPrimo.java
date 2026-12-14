package servicio;

import excepciones.CantidadInvalidaException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import modelo.MaterialPrimo;

//esta clase administra todas las materias primas del negocio
public class InventarioPrimo implements Serializable {
    private static final long serialVersionUID = 1L;

    //lista dinamica que almacena los materiales registrados
    private final List<MaterialPrimo> materiales = new ArrayList<>();

    //registra un material nuevo si no existe otro con el mismo nombre
    public boolean agregarNuevoMaterial(MaterialPrimo nuevo) {
        if (nuevo == null || buscarPorNombre(nuevo.getNombre()) != null) {
            return false;
        }
        materiales.add(nuevo);
        return true;
    }

    //busca un material por nombre exacto sin importar mayusculas
    public MaterialPrimo buscarPorNombre(String nombre) {
        if (nombre == null) return null;
        String buscado = MaterialPrimo.capitalizarPalabras(nombre);
        for (MaterialPrimo m : materiales) {
            if (m.getNombre().equalsIgnoreCase(buscado)) {
                return m;
            }
        }
        return null;
    }

    public boolean estaVacio() {
        return materiales.isEmpty();
    }

    public List<MaterialPrimo> getMateriales() {
        return materiales;
    }

    //resta existencias de un material aplicando la conversión y validando que no quede negativo
    public void restarStock(String nombreMaterial, double cantidad, String unidad) throws CantidadInvalidaException {
        MaterialPrimo m = buscarPorNombre(nombreMaterial);
        if (m == null) {
            throw new CantidadInvalidaException("El material '" + nombreMaterial + "' no existe en el inventario primo.");
        }
        m.restarCantidad(cantidad, unidad);
    }
}