package modelo;

import java.io.Serializable;
import java.text.DecimalFormat;
import java.util.LinkedHashMap;
import java.util.Map;
import servicio.InventarioPrimo;

//esta clase guarda los ingredientes necesarios para producir una sola unidad de un producto
public class Receta implements Serializable {
    private static final long serialVersionUID = 1L;

    //diccionario/HashMap ordenado : nombre del MaterialPrimo -> cantidad en su unidad base
    private final Map<String, Double> ingredientesBase = new LinkedHashMap<>();

    //agrega un ingrediente nuevo o actualiza su cantidad si ya estaba en la receta.
    public void agregarOActualizarIngrediente(String nombreMaterial, double cantidadEnBase) {
        if (nombreMaterial != null && cantidadEnBase > 0) {
            ingredientesBase.put(MaterialPrimo.capitalizarPalabras(nombreMaterial), cantidadEnBase);
        }
    }

    //elimina un ingrediente de la receta.
    public void eliminarIngrediente(String nombreMaterial) {
        if (nombreMaterial != null) {
            ingredientesBase.remove(MaterialPrimo.capitalizarPalabras(nombreMaterial));
        }
    }

    public boolean estaVacia() {
        return ingredientesBase.isEmpty();
    }

    public Map<String, Double> getIngredientesBase() {
        return ingredientesBase;
    }

    //calcula el costo bruto multiplicando la cantidad de cada ingrediente por su costo promedio
    public double calcularCostoBruto(InventarioPrimo inventarioPrimo, boolean incluirEnergia) {
        double suma = 0.0;
        for (Map.Entry<String, Double> entry : ingredientesBase.entrySet()) {
            MaterialPrimo mat = inventarioPrimo.buscarPorNombre(entry.getKey());
            if (mat != null) {
                suma += mat.getCostoPromedioBase() * entry.getValue();
            }
        }
        if (incluirEnergia) {
            suma *= 1.05;
        }
        return suma;
    }

    //genera el texto que se muestra en el panel derecho para comparar la receta antes de modificarse
    public String generarResumen(InventarioPrimo inventarioPrimo) {
        if (estaVacia()) return "N/A";
        DecimalFormat df = new DecimalFormat("#,##0.##");
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Double> entry : ingredientesBase.entrySet()) {
            MaterialPrimo mat = inventarioPrimo.buscarPorNombre(entry.getKey());
            String unidad = (mat != null) ? mat.getUnidadBase() : "unds";
            sb.append("- ").append(entry.getKey()).append(": ")
              .append(df.format(entry.getValue())).append(" ").append(unidad).append("\n");
        }
        return sb.toString().trim();
    }
}