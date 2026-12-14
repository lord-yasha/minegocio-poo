package modelo;

import excepciones.CantidadInvalidaException;
import java.io.Serializable;
import java.text.DecimalFormat;

//esta clase pertenece al paquete modelo e implementa Serializable e Inventariable.
public class MaterialPrimo implements Serializable, Inventariable {
    private static final long serialVersionUID = 1L;

    private String nombre;
    private boolean medible;
    private String unidadUsuario;     
    private String unidadBase;        
    private double factorBase;        //equivalencia: L=1000, kg=1000, lb=500 (colombiana), oz=28.3495, base=1
    private double cantidadBase;      //siempre se guarda en la unidad más pequeña para evitar errores de redondeo
    private double costoPromedioBase; //valor promedio de 1 unidad base
    private double ultimoCostoBase;   //valor de 1 unidad base de la última entrada registrada

    
    public MaterialPrimo(String nombre, boolean medible, String unidadUsuario, double cantidadIngresada, double costoTotal) {
        this.nombre = capitalizarPalabras(nombre);
        this.medible = medible;
        configurarUnidades(medible, unidadUsuario);
        double cantEnBase = convertirABase(cantidadIngresada, this.unidadUsuario);
        this.cantidadBase = cantEnBase;
        double costoUnitarioBase = cantEnBase > 0 ? (costoTotal / cantEnBase) : 0.0;
        this.costoPromedioBase = costoUnitarioBase;
        this.ultimoCostoBase = costoUnitarioBase;
    }

    //pone en mayúscula la primera letra de cada palabra del nombre.
    public static String capitalizarPalabras(String texto) {
        if (texto == null || texto.isBlank()) return "";
        String[] palabras = texto.trim().toLowerCase().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < palabras.length; i++) {
            if (!palabras[i].isEmpty()) {
                sb.append(Character.toUpperCase(palabras[i].charAt(0)))
                  .append(palabras[i].substring(1));
                if (i < palabras.length - 1) sb.append(" ");
            }
        }
        return sb.toString();
    }

    //normalizar las abreviaturas sin importar si el usuario escribio mayusculas o minusculas.
    public static String normalizarUnidad(String u) {
        if (u == null) return "unds";
        String t = u.trim();
        if (t.equalsIgnoreCase("l")) return "L";
        if (t.equalsIgnoreCase("ml")) return "mL";
        if (t.equalsIgnoreCase("kg")) return "kg";
        if (t.equalsIgnoreCase("gr") || t.equalsIgnoreCase("g")) return "gr";
        if (t.equalsIgnoreCase("lb")) return "lb";
        if (t.equalsIgnoreCase("oz")) return "oz";
        return t;
    }

    //define la unidad base y el factor de conversión según el tipo de medida.
    private void configurarUnidades(boolean medible, String unidadRaw) {
        if (!medible) {
            String u = (unidadRaw == null || unidadRaw.isBlank()) ? "unds" : unidadRaw.trim();
            this.unidadUsuario = u;
            this.unidadBase = u;
            this.factorBase = 1.0;
            return;
        }
        String u = normalizarUnidad(unidadRaw);
        this.unidadUsuario = u;
        switch (u) {
            case "L":
                this.unidadBase = "mL";
                this.factorBase = 1000.0;
                break;
            case "mL":
                this.unidadBase = "mL";
                this.factorBase = 1.0;
                break;
            case "kg":
                this.unidadBase = "gr";
                this.factorBase = 1000.0;
                break;
            case "lb":
                this.unidadBase = "gr";
                this.factorBase = 500.0; //libra colombiana
                break;
            case "oz":
                this.unidadBase = "gr";
                this.factorBase = 28.3495; //onza convertida a gramos
                break;
            case "gr":
            default:
                this.unidadUsuario = "gr";
                this.unidadBase = "gr";
                this.factorBase = 1.0;
                break;
        }
    }

    //convierte cualquier cantidad de una unidad compatible a la unidad más pequeña.
    public double convertirABase(double cantidad, String unidad) {
        if (!medible) return cantidad;
        String u = normalizarUnidad(unidad);
        switch (u) {
            case "L": return cantidad * 1000.0;
            case "mL": return cantidad;
            case "kg": return cantidad * 1000.0;
            case "lb": return cantidad * 500.0;
            case "oz": return cantidad * 28.3495;
            case "gr": return cantidad;
            default: return cantidad * factorBase;
        }
    }

    //convierte desde la unidad base hacia la unidad solicitada para mostrarla al usuario.
    public double convertirDesdeBase(double cantBase, String unidadDestino) {
        if (!medible) return cantBase;
        String u = normalizarUnidad(unidadDestino);
        switch (u) {
            case "L": return cantBase / 1000.0;
            case "mL": return cantBase;
            case "kg": return cantBase / 1000.0;
            case "lb": return cantBase / 500.0;
            case "oz": return cantBase / 28.3495;
            case "gr": return cantBase;
            default: return cantBase / factorBase;
        }
    }

    //devuelve las unidades compatibles para los menus de agregar, restar o crear recetas.
    public String[] getUnidadesCompatibles() {
        if (!medible) return new String[]{unidadUsuario};
        if (unidadBase.equals("mL")) return new String[]{"L", "mL"};
        return new String[]{"kg", "gr", "lb", "oz"};
    }

    //indica si el usuario registro una unidad mayor a la unidad base (ej. L frente a mL).
    public boolean usaUnidadMayor() {
        return medible && !unidadUsuario.equals(unidadBase);
    }

    //suma existencias con un valor total nuevo despues recalcula el promedio y actualiza el ultimo costo.
    public void agregarConCostoTotal(double cantidad, String unidad, double costoTotalNuevo) {
        double cantAgregadaBase = convertirABase(cantidad, unidad);
        if (cantAgregadaBase <= 0) return;
        double valorActualTotal = this.cantidadBase * this.costoPromedioBase;
        double nuevaCantidadTotal = this.cantidadBase + cantAgregadaBase;
        this.costoPromedioBase = (valorActualTotal + costoTotalNuevo) / nuevaCantidadTotal;
        this.ultimoCostoBase = costoTotalNuevo / cantAgregadaBase;
        this.cantidadBase = nuevaCantidadTotal;
    }

    //suma existencias usando el ultimo precio o el precio promedio ya registrado.
    public void agregarConCostoUnitarioBase(double cantidad, String unidad, double costoPorUnidadBase) {
        double cantAgregadaBase = convertirABase(cantidad, unidad);
        if (cantAgregadaBase <= 0) return;
        double costoTotalNuevo = cantAgregadaBase * costoPorUnidadBase;
        double valorActualTotal = this.cantidadBase * this.costoPromedioBase;
        double nuevaCantidadTotal = this.cantidadBase + cantAgregadaBase;
        this.costoPromedioBase = (valorActualTotal + costoTotalNuevo) / nuevaCantidadTotal;
        this.cantidadBase = nuevaCantidadTotal;
    }

    //resta existencias sin alterar el precio promedio si queda negativo lanza excepcion propia
    public void restarCantidad(double cantidad, String unidad) throws CantidadInvalidaException {
        double cantRestarBase = convertirABase(cantidad, unidad);
        if (cantRestarBase <= 0) {
            throw new CantidadInvalidaException("La cantidad a restar debe ser mayor que cero.");
        }
        if (cantRestarBase > this.cantidadBase + 1e-6) {
            throw new CantidadInvalidaException(
                "No es posible restar más de lo que hay en el inventario (" + formatearCantidad() + ").");
        }
        this.cantidadBase = Math.max(0.0, this.cantidadBase - cantRestarBase);
    }

    //reemplaza la cantidad directamente (corrección manual) sin modificar el costo promedio
    public void corregirCantidad(double nuevaCantidadEnUnidadUsuario) {
        this.cantidadBase = convertirABase(nuevaCantidadEnUnidadUsuario, this.unidadUsuario);
    }

    //cambia el costo promedio a partir del nuevo valor ingresado en la unidad del usuario
    public void modificarPrecioPromedioDesdeUnidadUsuario(double nuevoPrecioUnidadUsuario) {
        this.costoPromedioBase = nuevoPrecioUnidadUsuario / this.factorBase;
    }

    //cambia la cantidad disponible, si usa unidad mayor muestra ambas, si no solo la pequeña
    public String formatearCantidad() {
        DecimalFormat df = new DecimalFormat("#,##0.##");
        if (usaUnidadMayor()) {
            double cantMayor = convertirDesdeBase(cantidadBase, unidadUsuario);
            return df.format(cantMayor) + " " + unidadUsuario + " ó " + df.format(cantidadBase) + " " + unidadBase;
        }
        return df.format(cantidadBase) + " " + unidadBase;
    }

    //formatea el texto de precios para mostrarlo en las opciones de agregar o modificar
    public String formatearPrecioInfo(boolean usarUltimo) {
        DecimalFormat df = new DecimalFormat("#,##0.####");
        double base = usarUltimo ? ultimoCostoBase : costoPromedioBase;
        if (usaUnidadMayor()) {
            double precioMayor = base * factorBase;
            return "1 " + unidadUsuario + ": $" + df.format(precioMayor) + " ó 1 " + unidadBase + ": $" + df.format(base);
        }
        return "1 " + unidadBase + ": $" + df.format(base);
    }

    //implementación de la interfaz Inventariable
    @Override
    public String getNombre() {
        return nombre;
    }

    @Override
    public String getResumenInventario() {
        return nombre + ": " + formatearCantidad();
    }

    
    public void setNombre(String nombre) {
        this.nombre = capitalizarPalabras(nombre);
    }

    public boolean isMedible() { return medible; }
    public String getUnidadUsuario() { return unidadUsuario; }
    public String getUnidadBase() { return unidadBase; }
    public double getFactorBase() { return factorBase; }
    public double getCantidadBase() { return cantidadBase; }
    public double getCostoPromedioBase() { return costoPromedioBase; }
    public double getUltimoCostoBase() { return ultimoCostoBase; }
}