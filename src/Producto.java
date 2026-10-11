// Una clase define los datos y las operaciones de sus objetos.
// Cada objeto Producto tendrá sus propios valores.
public class Producto {

    // ATRIBUTOS

    // private: otras clases no pueden acceder directamente al atributo.
    // final: una vez inicializado, no podemos asignarle otro valor.
    // En este primer diseño, código y nombre quedan fijos.
    private final String codigo;
    private final String nombre;

    // El precio se guarda en pesos enteros.
    // Podremos modificarlo mediante una operación validada más adelante.
    private long precioPesos;

    // Cantidad de unidades disponibles del artículo.
    private int stock;


    // CONSTRUCTOR

    // El constructor tiene el mismo nombre que la clase.
    // No lleva un tipo de retorno: ni void, ni String, ni otro.
    // Se ejecuta cuando escribimos new Producto(...).
    public Producto(String codigo, String nombre,
                    long precioPesos, int stock) {

        // Validamos el código recibido.
        // null significa que no se recibió una referencia a un texto.
        // isBlank() detecta textos vacíos o formados solo por espacios.
        // || significa "o".
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException(
                    "El codigo del producto no puede estar vacio.");
        }

        // Aplicamos la misma validación al nombre.
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre del producto no puede estar vacio.");
        }

        // Para nuestro prototipo admitimos precios positivos
        // de hasta mil millones de pesos por unidad.
        // La L indica que el número está escrito como un long.
        if (precioPesos <= 0 || precioPesos > 1000000000L) {
            throw new IllegalArgumentException(
                    "El precio debe estar entre 1 y 1000000000 pesos.");
        }

        // Se permite stock cero: representa un producto agotado.
        // Un millón es un límite que elegimos para este prototipo.
        if (stock < 0 || stock > 1000000) {
            throw new IllegalArgumentException(
                    "El stock debe estar entre 0 y 1000000 unidades.");
        }

        // Los datos son válidos: los guardamos en este objeto.
        // A la izquierda: el atributo del objeto.
        // A la derecha: el parámetro recibido por el constructor.
        this.codigo = codigo;
        this.nombre = nombre;
        this.precioPesos = precioPesos;
        this.stock = stock;
    }


    // MÉTODOS DE CONSULTA: GETTERS

    // public permite llamar al método desde otras clases.
    // String indica el tipo de dato que devuelve.
    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    // Devuelve el precio guardado en este objeto.
    public long getPrecioPesos() {
        return precioPesos;
    }

    // Consultar el stock no modifica las existencias.
    public int getStock() {
        return stock;
    }

    // OPERACIONES DEL PRODUCTO

// Devuelve true si podemos atender la cantidad solicitada.
// Devuelve false si la cantidad es inválida o supera las existencias.
// Este método solamente consulta: no cambia el stock.
public boolean tieneStock(int cantidad) {

    // && significa "y": ambas condiciones deben ser verdaderas.
    // Pedir cero o una cantidad negativa no es una solicitud válida.
    return cantidad > 0 && cantidad <= stock;
}


// Aumenta las existencias cuando llegan nuevas unidades al negocio.
public boolean reponer(int cantidad) {

    // La cantidad debe ser positiva.
    // Además, el stock resultante no puede superar un millón.
    //
    // Ejemplo: si hay 999990 unidades, solamente caben 10 más.
    // Por eso calculamos primero: 1000000 - stock.
    if (cantidad <= 0 || cantidad > 1000000 - stock) {
        return false; // Rechaza la operación sin modificar nada.
    }

    // += suma la cantidad al valor actual del atributo.
    // Equivale a: stock = stock + cantidad;
    stock += cantidad;

    // Llegar aquí significa que la reposición sí se realizó.
    return true;
}


// Cambia el precio únicamente cuando el nuevo valor es válido.
public boolean cambiarPrecio(long nuevoPrecio) {

    // Conservamos los mismos límites que utiliza el constructor.
    if (nuevoPrecio <= 0 || nuevoPrecio > 1000000000L) {
        return false; // El precio anterior se conserva.
    }

    // Guardamos el nuevo precio en el atributo del objeto.
    precioPesos = nuevoPrecio;

    // Confirmamos que el cambio se realizó.
    return true;
}


    // DESCRIPCIÓN DEL OBJETO

    // Todas las clases Java heredan un método toString() de Object.
    // @Override indica que estamos proporcionando nuestra propia versión.
    @Override
    public String toString() {

        // Construimos y devolvemos un texto con los datos del producto.
        // Este método devuelve texto; no lo imprime por sí mismo.
        return codigo + " | " + nombre
                + " | $" + precioPesos
                + " | Existencias: " + stock;
    }
}