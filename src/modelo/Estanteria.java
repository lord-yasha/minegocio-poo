package modelo;
// Esta clase pertenece al paquete modelo.
public class Estanteria implements java.io.Serializable {
    private static final long serialVersionUID = 1L;


    // Atributos
    // Matriz bidimensional que guarda productos por fila y columna.
    // Un valor null significa que el espacio está vacío.
    private Producto[][] posiciones;

    // Constructor que recibe filas y columnas, crea la matriz y no permite valores menores a 1.
    public Estanteria(int filas, int columnas) {
        if (filas < 1 || columnas < 1) {
            throw new IllegalArgumentException("Las dimensiones de la estantería deben ser mayores o iguales a 1.");
        }
        this.posiciones = new Producto[filas][columnas];
        // Nota: Al crear la matriz de objetos en Java, todas las posiciones se inicializan por defecto en null.
    }

    // Métodos

    // Coloca un producto en una posición válida y disponible (si está vacía).
    public boolean colocarProducto(int fila, int columna, Producto producto) {
        if (!esPosicionValida(fila, columna)) {
            return false;
        }

        if (producto == null) {
            return false;
        }

        if (posiciones[fila][columna] != null) {
            return false;
        }

        posiciones[fila][columna] = producto;
        return true;
    }

    // Consulta qué producto hay en una posición específica.
    public Producto consultarPosicion(int fila, int columna) {
        if (!esPosicionValida(fila, columna)) {
            return null;
        }
        return posiciones[fila][columna];
    }

    // Retira un producto de determinada posición (dejándola vacía / null).
    public boolean retirarProducto(int fila, int columna) {
        if (!esPosicionValida(fila, columna)) {
            return false;
        }

        if (posiciones[fila][columna] == null) {
            return false;
        }

        posiciones[fila][columna] = null;
        return true;
    }

    // Método auxiliar para comprobar si las coordenadas están dentro del rango de la matriz.
    public boolean esPosicionValida(int fila, int columna) {
        return fila >= 0 && fila < posiciones.length && columna >= 0 && columna < posiciones[0].length;
    }

    // Getters
    public int getFilas() {
        return posiciones.length;
    }

    public int getColumnas() {
        return posiciones[0].length;
    }

    // toString para mostrar la estantería o vitrina en consola
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("--- ESTANTERÍA / VITRINA ---\n");
        for (int i = 0; i < posiciones.length; i++) {
            for (int j = 0; j < posiciones[i].length; j++) {
                sb.append("[ ");
                if (posiciones[i][j] == null) {
                    sb.append("Vacío");
                } else {
                    sb.append(posiciones[i][j].getNombre());
                }
                sb.append(" ]\t");
            }
            sb.append("\n");
        }
        return sb.toString();
    }
}
