package app;
// punto de entrada y menú de consola
import java.util.Scanner;
// clases que utiliza el menú:
import modelo.Cliente;
import modelo.Direccion;
import modelo.InventarioProductos;
import modelo.Pedido;
import modelo.Producto;
import servicio.Caja;
import servicio.Caja;
import servicio.Negocio;

public class Main{
    public static void main(String[] args) {
        Scanner scan = new Scanner(System.in);
        int opcion;
        String opcionVerificar = null;
        //inicio de las listas enlazadas (null = lista vacía)
        //Cliente primerCliente = null;
        //InventarioProductos primerProducto = null;
        // lo anterior se reemplaza por esto:
        // Una sola instancia conserva los clientes durante la ejecución.
        Negocio negocio = new Negocio();

        // El inventario todavía utiliza su lista enlazada.
        //InventarioProductos primerProducto = null;

        Pedido pedidoActual = null;
        // Mantiene el pedido al volver a mostrar el menú
        int numeroPedido = 1;
        // número que se asigna al siguiente pedido creado
        Caja caja = new Caja();
        // crea una sola caja antes del bucle principal, eso conserva las ventas mientras corre el programa

        System.out.println("Shielle Pastelería y panadería artesanal");
        System.out.println("Siempre que aparezca un menú, escriba el número de la opcion correspondiente que esta antes de la opcion \n((#.) con # como el número)");
        do{
            System.out.println("\nMENÚ DE OPCIONES");
            System.out.println("1. PEDIDOS");
            System.out.println("2. CAJA");
            System.out.println("3. CLIENTES");
            System.out.println("4. PRODUCTOS");
            System.out.println("5. INVENTARIO");
            System.out.println("6. CALCULAR COSTO");
            System.out.println("0. Salir");
            System.out.print("Ingrese una opción: ");

            opcionVerificar = scan.nextLine();
            // se usara matches aca, que servira para identificar si el usuario ingreso un numero o caracteres
            if (opcionVerificar.matches("-?\\d+")) {
            opcion = Integer.parseInt(opcionVerificar);
        } 
            else {
            opcion = -1; 
        }
            switch (opcion){
                case 1:
                    do{
                        System.out.println("\nMENÚ DE PEDIDOS");
                        System.out.println("1. Crear Pedido");
                        System.out.println("2. Ver Pedidos en Curso");
                        System.out.println("3. Confirmar Entrega");
                        System.out.println("4. Cancelar Pedido");
                        System.out.println("5. Registar Venta Ordinaria");
                        System.out.println("6. Historial de Ultimos Pedidos");
                        System.out.println("7. Añadir producto al pedido");
                        System.out.println("8. Cobrar pedido");
                        System.out.println("9. Volver a Menú Anterior");
                        System.out.println("0. Salir");
                        System.out.print("Ingrese una opción: ");

                        opcion = scan.nextInt();
                        scan.nextLine();

                        switch (opcion){
                            case 1: {
                                System.out.println("\nCrear Pedido...");
                                
                                if (pedidoActual != null) {
                                    // por ahora se maneja un pedido a la vez
                                    System.out.println("Ya existe un pedido en curso, consúltelo en la opción 2.");
                                    break; 
                                }
                                //if (primerCliente == null) {
                                if (negocio.getCantidadClientes() == 0) {
                                    System.out.println("No hay clientes registrados. Regístrelo primero en CLIENTES.");
                                    break;
                                }
                                //se pide el cliente al que pertenece el pedido
                                System.out.print("Ingrese el número de teléfono del cliente: ");
                                //Cliente clientePedido = buscarCliente(primerCliente, scan.nextLine().trim());
                                // Busca al cliente en el arreglo administrado por Negocio.
                                Cliente clientePedido = negocio.buscarCliente(scan.nextLine().trim());
                                if (clientePedido == null) {
                                    System.out.println("Cliente no encontrado. Regístrelo primero en CLIENTES.");
                                    break;
                                }
                                // System.out.println("Pedido para:\n" + clientePedido);
                                pedidoActual = new Pedido(numeroPedido, clientePedido);
                                // Crea el pedido y lo guarda en la variable declarada antes del bucle
                                numeroPedido++;
                                // actualiza el número de pedido para un nuevo pedido
                                System.out.println("Pedido #" + pedidoActual.getNumero() + " ha sido creado.");
                                System.out.println("Cliente: " + pedidoActual.getCliente().getNombre());
                                System.out.println("No hay productos aún");
                                break;
                            }
                            case 2:
                                if (pedidoActual == null ) {
                                    System.out.println("No hay pedidos abiertos");
                                } else {
                                    System.out.println("Cliente: " + pedidoActual.getCliente().getNombre());
                                    System.out.println(pedidoActual);
                                    // println usa toString de Pedido
                                }
                                break;
                            case 3: {
                            // Opción: Confirmar Entrega.
                                if (pedidoActual == null) {
                                System.out.println("No hay un pedido para entregar.");
                                break; // Sale de este caso y vuelve a mostrar el menú.
                                }

                            // entregar() comprueba que esté en curso y pagado.
                            // Devuelve true si pudo registrar la entrega.
                                if (pedidoActual.entregar()) {
                                    System.out.println("Entrega confirmada del pedido #" + pedidoActual.getNumero());

                            // Liberamos el espacio para atender al siguiente cliente.
                            // Esto no modifica el acumulado de ventas de Caja.
                                    pedidoActual = null;
                                } else {
                                    System.out.println("No se puede entregar: el pedido debe estar " + "en curso y pagado.");
                                }

                                break;
    
                            }

                            case 4: {
                                // Opción: Cancelar Pedido.
                                if (pedidoActual == null) {
                                System.out.println("No hay un pedido para cancelar.");
                                break;
                                }

                                // cancelar() comprueba que esté en curso y sin pagar.
                                if (pedidoActual.cancelar()) {
                                    System.out.println("Pedido #" + pedidoActual.getNumero() + " cancelado.");

                                    // Permitimos crear otro pedido.
                                    // No reponemos inventario porque aún no se había cobrado y por tanto, no se habían descontado existencias.
                                    pedidoActual = null;
                                } else {
                                    System.out.println("No se puede cancelar: el pedido ya está pagado " + "o dejó de estar en curso.");
                                }

                                break;
                            }
                            
                            case 5:
                                break;
                            case 6:
                                break;
                            case 7: {
                                if (pedidoActual == null) {
                                    // nose pueden añadir productos si no hay un pedido
                                    System.out.println("No hay un pedido creado!, debe crearse un pedido primero");
                                    break;
                                }

                                if (pedidoActual.isPagado()) {
                                    // no se pueden añadir productos a un pedido ya pagado
                                    System.out.println("El pedido ya ha sido pagado, no se pueden añadir productos.");
                                    break;
                                }

                                System.out.print("Nombre del producto: ");
                                InventarioProductos inventario = negocio.buscarProducto(scan.nextLine().trim());
                                // busca por nombre en el inventario
                                if (inventario == null) {
                                    System.out.println("Producto no encontrado en inventario.");
                                    break;
                                }

                                System.out.print("Cantidad a añadir: ");

                                if (!scan.hasNextInt()) {
                                    // verifica que solo se escriban números en la cantidad y no letras
                                    scan.nextLine();
                                    // descarta si se ingresan letras y no números
                                    System.out.println("Cantidad inválida (debe ser un número entero).");
                                    break;
                                    // regresa al menú de pedidos sin añadir el producto
                                }

                                int cantidad = scan.nextInt();
                                scan.nextLine();

                                if (cantidad <= 0) {
                                    System.out.println("Cantidad inválida (debe ser mayor que cero).");
                                    break;
                                }

                                Producto producto = inventario.getProducto();
                                // obtiene el objeto Producto del inventario
                                long cantidadAcumulada = pedidoActual.getCantidadSolicitada(producto);
                                //cuenta las unidades previamente añadidas al pedido
                                if (cantidadAcumulada + cantidad > inventario.getCantidadExistente()) {
                                    System.out.println("No hay suficiente inventario. Solo se pueden añadir " + (inventario.getCantidadExistente() - cantidadAcumulada) + " unidades más de este producto.");
                                    break;
                                }

                                if (pedidoActual.agregarDetalle(producto, cantidad)) {
                                    System.out.println("Producto añadido al pedido.");
                                    System.out.println(pedidoActual);
                                } else {
                                    System.out.println("No se pueden añadir más productos al pedido (límite de 3 detalles).");
                                }

                                break;
                                
                            }

                            case 8: {
                                if (pedidoActual == null || pedidoActual.estaVacio()) {
                                    System.out.println("Primero toca crear un pedido y añada los productos.");
                                    break;
                                }

                                if (pedidoActual.isPagado()) {
                                    System.out.println("El pedido ya ha sido pagado.");
                                    // verifica que si el pedido ya se pagó, vuelve al menú
                                    break;
                                }
                                System.out.println(pedidoActual);
                                System.out.print("Dinero recibido (sin decimales): ");

                                if (!scan.hasNextLong()) {
                                    scan.nextLine();
                                    // comprueba que la entrada sea un número entero, también descarta que se ingresen datos erróneos
                                    System.out.println("Cantidad inválida (debe ser un número entero).");
                                    break;
                                }

                                long recibido = scan.nextLong();
                                scan.nextLine();
                                // salto de línea
                                caja.cobrar(pedidoActual, negocio, recibido);
                                // envía a caja el pedido, inventario y el dinero recibido
                                break;
                            }

                            case 0:
                                break;
                            case 9:
                                opcion = -99;
                                break;
                            default:
                                System.out.println("Opción no válida. Por favor, seleccione una opción del menú.");
                                break;
                        }
                    } while (opcion != 0 && opcion !=-99);
                    if (opcion == -99 || opcion == 0) {
                        opcion = -1;
                    }
                    break;

                case 2:
                    do{
                        System.out.println("\nMENÚ DE CAJA");
                        System.out.println("1. Total de ventas cobradas");
                        System.out.println("2. Info de Productos Vendidos");
                        System.out.println("3. Info de Compradores");
                        System.out.println("9. Volver a Menú Anterior");
                        System.out.println("0. Salir");
                        System.out.print("Ingrese una opción: ");

                        opcion = scan.nextInt();
                        scan.nextLine();

                        switch (opcion){
                            case 1:
                                System.out.println("Ventas cobradas: " + caja.getTotalVentas());
                                break;
                            case 2:
                                break;
                            case 3:
                                break;
                            case 0:
                                break;
                            case 9:
                                opcion = -99;
                                break;
                            default:
                                System.out.println("Opción no válida. Por favor, seleccione una opción del menú.");
                                break;
                        }
                    } while (opcion != 0 && opcion !=-99);
                    if (opcion == -99 || opcion == 0) {
                        opcion = -1;
                    }
                    break;

                case 3:
                    do{
                        System.out.println("\nMENÚ DE CLIENTES");
                        System.out.println("1. Registrar Nuevo Cliente");
                        System.out.println("2. Modificar Datos de Cliente");
                        System.out.println("3. Borrar Cliente");
                        System.out.println("4. Ver Info de Clientes");
                        System.out.println("9. Volver a Menú Anterior");
                        System.out.println("0. Salir");
                        System.out.print("Ingrese una opción: ");

                        opcion = scan.nextInt();
                        scan.nextLine();

                        switch (opcion){
                            case 1: {
                                System.out.println("\nAñadir Cliente...");
                                System.out.print("Ingrese el nombre del cliente: ");
                                String nombre = scan.nextLine();
                                System.out.print("Ingrese el número de teléfono: ");
                                String numero = scan.nextLine().trim();

                                //se revisa antes de crear el objeto para no repetir números
                                if (numero.isBlank()) {
                                    System.out.println("El número no puede estar vacío.");
                                    break;
                                }
                                //if (buscarCliente(primerCliente, numero) != null) {
                                if (negocio.buscarCliente(numero) != null) {
                                    System.out.println("Ya existe un cliente con ese número.");
                                    break;
                                }

                                System.out.print("Ingrese persona de respaldo (opcional/presione enter): ");
                                String pRespaldo = scan.nextLine();
                                System.out.print("Ingrese número de respaldo (opcional/presione enter): ");
                                String nRespaldo = scan.nextLine();

                                System.out.print("¿Desea incluir dirección? (1: Sí / 2: No): ");
                                int opcDir = scan.nextInt();
                                scan.nextLine();

                                Cliente nuevoCliente;
                                if (opcDir == 1) {
                                    System.out.print("Ingrese la dirección: ");
                                    String direccion = scan.nextLine();
                                    System.out.print("Ingrese indicaciones extra del lugar(opcional/presione enter):");
                                    String indicaciones = scan.nextLine();
                                    System.out.print("¿Está fuera de cobertura? (1: Sí / 2: No): ");
                                    boolean lejos = scan.nextInt() == 1;
                                    scan.nextLine();

                                    Direccion dir;
                                    if (indicaciones.isBlank()) {
                                        dir = new Direccion(lejos, direccion);
                                    } else {
                                        dir = new Direccion(lejos, direccion, indicaciones);
                                    }
                                    nuevoCliente = new Cliente(nombre, numero, pRespaldo, nRespaldo, dir);
                                    if (nuevoCliente.getDireccion() == null) {
                                        System.out.println("Aviso: la dirección está fuera de cobertura y no se guardó.");
                                    }
                                } else {
                                    nuevoCliente = new Cliente(nombre, numero, pRespaldo, nRespaldo);
                                }

                                //el nuevo cliente apunta al que era el primero y pasa a ser el primero
                                //nuevoCliente.setSiguiente(primerCliente);
                                //primerCliente = nuevoCliente;
                                //System.out.println("Acción realizada con éxito.");
                                // se reemplaza por:
                                // Negocio valida al cliente y lo guarda en el arreglo.
                                // Solo anunciamos éxito si el registro devuelve true.
                                if (negocio.registrarCliente(nuevoCliente)) {
                                    System.out.println("Acción realizada con éxito.");
                                } else {
                                    System.out.println("No se pudo registrar: revise nombre y teléfono, " + "que el teléfono no esté repetido " + "y que no se haya alcanzado el límite de 100 clientes.");
                                }
                                break;
                            }
                            case 2: {
                                System.out.print("Número del cliente a modificar: ");
                                //Cliente c = buscarCliente(primerCliente, scan.nextLine().trim());
                                Cliente c = negocio.buscarCliente(scan.nextLine().trim());
                                if (c == null) {
                                    System.out.println("Cliente no encontrado.");
                                    break;
                                }
                                System.out.println("Deje vacío (enter) lo que no quiera cambiar.");

                                System.out.print("Nuevo nombre: ");
                                String n = scan.nextLine();
                                if (!n.isBlank()) c.setNombre(n.trim());

                                System.out.print("Nuevo número: ");
                                String num = scan.nextLine().trim();
                                if (!num.isBlank()) {
                                    //if (buscarCliente(primerCliente, num) != null) {
                                    if (negocio.buscarCliente(num) != null) {
                                        System.out.println("Ese número ya existe, no se cambió.");
                                    } else {
                                        c.setNumero(num);
                                    }
                                }

                                System.out.print("Nueva persona de respaldo: ");
                                String pr = scan.nextLine();
                                if (!pr.isBlank()) c.setPersonaRespaldo(pr.trim());

                                System.out.print("Nuevo número de respaldo: ");
                                String nr = scan.nextLine();
                                if (!nr.isBlank()) c.setNumeroRespaldo(nr.trim());

                                System.out.print("¿Cambiar dirección? (1: Sí / 2: No): ");
                                int cambiar = scan.nextInt();
                                scan.nextLine();
                                if (cambiar == 1) {
                                    System.out.print("Ingrese la dirección: ");
                                    String d = scan.nextLine();
                                    System.out.print("Ingrese indicaciones extra del lugar(opcional/presione enter):");
                                    String ind = scan.nextLine();
                                    System.out.print("¿Está fuera de cobertura? (1: Sí / 2: No): ");
                                    boolean lejos2 = scan.nextInt() == 1;
                                    scan.nextLine();

                                    if (ind.isBlank()) {
                                        c.setDireccion(new Direccion(lejos2, d));
                                    } else {
                                        c.setDireccion(new Direccion(lejos2, d, ind));
                                    }
                                    if (c.getDireccion() == null) {
                                        System.out.println("Aviso: fuera de cobertura, el cliente quedó sin dirección.");
                                    }
                                }
                                System.out.println("Acción realizada con éxito.");
                                break;
                            }
                            //case 3: {
                                //System.out.print("Número del cliente a borrar: ");
                                //String numBorrar = scan.nextLine().trim();
                                //if (buscarCliente(primerCliente, numBorrar) == null) {
                                    //System.out.println("Cliente no encontrado.");
                                //} else {
                                    //primerCliente = eliminarCliente(primerCliente, numBorrar);
                                    //Cliente.restarContador();
                                    //System.out.println("Cliente eliminado.");
                                //}
                                //break;
                            //}
                            case 3: {
                                System.out.print("Número del cliente a borrar: ");
                                String numBorrar = scan.nextLine().trim();

                                // Negocio busca, elimina y actualiza su contador.
                                if (negocio.eliminarCliente(numBorrar)) {
                                    System.out.println("Cliente eliminado.");
                                } else {
                                    System.out.println("Cliente no encontrado.");
                                }

                                break;
                            }
                            case 4: {
                                System.out.print("Número a buscar (enter para ver todos): ");
                                String numVer = scan.nextLine().trim();

                                if (numVer.isBlank()) {
                                    // Enter sin teléfono significa mostrar todos los clientes.
                                    if (negocio.getCantidadClientes() == 0) {
                                        System.out.println("No hay clientes.");
                                    }

                                    // Recorremos las posiciones ocupadas del arreglo.
                                    for (int i = 0; i < negocio.getCantidadClientes(); i++) {
                                        Cliente actual = negocio.getCliente(i);

                                        // println utiliza el toString() del cliente.
                                        System.out.println(actual + "\n---");
                                    }

                                    System.out.println(
                                            "Total de clientes: " + negocio.getCantidadClientes());

                                } else {
                                    // Si escribieron un teléfono, buscamos únicamente ese cliente.
                                    Cliente encontrado = negocio.buscarCliente(numVer);

                                    if (encontrado == null) {
                                        System.out.println("Cliente no encontrado.");
                                    } else {
                                        System.out.println(encontrado);
                                    }
                                }

                                break;
                            }
                            case 0:
                                break;
                            case 9:
                                opcion = -99;
                                break;
                            default:
                                System.out.println("Opción no válida. Por favor, seleccione una opción del menú.");
                                break;
                        }
                    }while (opcion != 0 && opcion !=-99);
                    if (opcion == -99 || opcion == 0) {
                        opcion = -1;
                    }
                    break;

                case 4:
                    do {
                        System.out.println("\nMENÚ DE PRODUCTOS");
                        System.out.println("1. Consultar menú de productos");
                        System.out.println("2. Añadir producto");
                        System.out.println("3. Eliminar producto");
                        System.out.println("4. Productos de temporada");
                        System.out.println("9. Volver a Menú Anterior");
                        System.out.println("0. Regresar al menú principal");
                        System.out.print("Seleccione una opción: ");

                        opcion = scan.nextInt();
                        scan.nextLine();

                        switch (opcion) {
                            case 1: {
                                if (negocio.getCantidadProductos() == 0) {
                                    System.out.println("No hay productos registrados.");
                                }

                                // Recorremos únicamente las posiciones ocupadas del arreglo.
                                // i comienza en cero porque esa es la primera posición.
                                for (int i = 0; i < negocio.getCantidadProductos(); i++) {
                                    InventarioProductos actual = negocio.getInventario(i);

                                    // Cada registro contiene el producto y sus existencias.
                                    // Aquí mostramos solamente la información del producto.
                                    System.out.println(actual.getProducto() + "\n---");
                                }

                                break;
                            }
                            case 2: {
                                System.out.println("\nAñadir Producto...");
                                System.out.print("Nombre del producto: ");
                                String nombreProd = scan.nextLine().trim();
                                if (nombreProd.isBlank()) {
                                    System.out.println("El nombre no puede estar vacío.");
                                    break;
                                }
                                if (negocio.buscarProducto(nombreProd) != null) {
                                    System.out.println("Ya existe un producto con ese nombre.");
                                    break;
                                }
                                System.out.print("Código (opcional/presione enter): ");
                                String codigo = scan.nextLine();
                                System.out.print("Precio en pesos: ");
                                long precio = scan.nextLong();
                                scan.nextLine();
                                if (precio < 0) {
                                    System.out.println("El precio no puede ser negativo.");
                                    break;
                                }
                                System.out.print("Descripción (opcional/presione enter): ");
                                String descripcion = scan.nextLine().trim();
                                if (descripcion.isBlank()) descripcion = "N/A";
                                System.out.print("¿Es de temporada? (1: Sí / 2: No): ");
                                boolean temporada = scan.nextInt() == 1;
                                scan.nextLine();
                                System.out.print("Cantidad inicial en inventario: ");
                                int cantidadInicial = scan.nextInt();
                                scan.nextLine();
                                if (cantidadInicial < 0) {
                                    System.out.println("La cantidad no puede ser negativa.");
                                    break;
                                }

                                Producto nuevoProducto = new Producto(nombreProd, codigo, precio, descripcion, temporada);
                                // Negocio crea el registro de inventario y lo guarda en su arreglo.
                                // Main entrega los datos y muestra el resultado.
                                if (negocio.registrarProducto(nuevoProducto, cantidadInicial)) {
                                    System.out.println("Acción realizada con éxito.");
                                } else {
                                    System.out.println(
                                            "No se pudo registrar: producto repetido o inventario lleno.");
                                }
                                break;
                            }
                            case 3: {
                                System.out.print("Nombre del producto a eliminar: ");
                                String nombreBorrar = scan.nextLine().trim();

                                // Negocio elimina el registro y desplaza los siguientes
                                // para que no queden posiciones vacías entre los productos.
                                if (negocio.eliminarProducto(nombreBorrar)) {
                                    System.out.println("Producto eliminado.");
                                } else {
                                    System.out.println("Producto no encontrado.");
                                }

                                break;
                            }
                            case 4: {
                                boolean hayTemporada = false;

                                // Revisamos cada producto almacenado en el arreglo.
                                for (int i = 0; i < negocio.getCantidadProductos(); i++) {
                                    InventarioProductos actual = negocio.getInventario(i);

                                    if (actual.getProducto().isEsTemporada()) {
                                        System.out.println(actual.getProducto() + "\n---");
                                        hayTemporada = true;
                                    }
                                }

                                // Si ninguno cumplió la condición, informamos al usuario.
                                if (!hayTemporada) {
                                    System.out.println("No hay productos de temporada.");
                                }

                                break;
                            }
                            case 0:
                                System.out.println("Regresando al menú principal...");
                                break;
                            case 9:
                                opcion = -99;
                                break;
                            default:
                                System.out.println("Opción no válida. Por favor, seleccione una opción del menú.");
                                break;
                        }
                    }while (opcion != 0 && opcion !=-99);
                    if (opcion == -99 || opcion == 0) {
                        opcion = -1;
                    }
                    break;

                case 5:
                    do {
                        System.out.println("\nMENÚ DE INVENTARIO");
                        System.out.println("1. Inventario de productos");
                        System.out.println("2. Inventario de materia prima");
                        System.out.println("9. Volver a Menú Anterior");
                        System.out.println("0. Regresar al menú principal");
                        System.out.print("Seleccione una opción: ");

                        opcion = scan.nextInt();
                        scan.nextLine();

                        switch (opcion) {
                            case 1:
                                do {
                                    System.out.println("\nINVENTARIO DE PRODUCTOS");
                                    System.out.println("1. Consultar inventario");
                                    System.out.println("2. Añadir inventario");
                                    System.out.println("3. Restar inventario");
                                    System.out.println("9. Volver a Menú Anterior");
                                    System.out.println("0. Regresar al menú principal");
                                    System.out.print("Seleccione una opción: ");

                                    opcion = scan.nextInt();
                                    scan.nextLine();

                                    switch (opcion) {
                                        case 1: {
                                            System.out.println("Consultar Inventario ---");
                                            System.out.print("Nombre del producto (enter para ver todos): ");
                                            String nombreConsulta = scan.nextLine().trim();
                                            if (nombreConsulta.isBlank()) {
                                                if (negocio.getCantidadProductos() == 0) {
                                                    System.out.println("No hay productos registrados.");
                                                }

                                                // Enter significa consultar todos los registros del arreglo.
                                                for (int i = 0; i < negocio.getCantidadProductos(); i++) {
                                                    InventarioProductos actual = negocio.getInventario(i);
                                                    actual.consultarExistencias();
                                                    System.out.println("---");
                                                }
                                            } else {
                                                InventarioProductos inv = negocio.buscarProducto(nombreConsulta);
                                                if (inv == null) {
                                                    System.out.println("Producto no encontrado.");
                                                } else {
                                                    inv.consultarExistencias();
                                                }
                                            }
                                            break;
                                        }
                                        case 2: {
                                            System.out.println("Añadir Inventario");
                                            System.out.print("Nombre del producto: ");
                                            InventarioProductos invSumar = negocio.buscarProducto(scan.nextLine());
                                            if (invSumar == null) {
                                                System.out.println("Producto no encontrado.");
                                                break;
                                            }
                                            System.out.print("Cantidad a añadir: ");
                                            int cantSumar = scan.nextInt();
                                            scan.nextLine();
                                            invSumar.agregarStock(cantSumar);
                                            break;
                                        }
                                        case 3: {
                                            System.out.println("Restar Inventario");
                                            System.out.print("Nombre del producto: ");
                                            InventarioProductos invRestar = negocio.buscarProducto(scan.nextLine());
                                            if (invRestar == null) {
                                                System.out.println("Producto no encontrado.");
                                                break;
                                            }
                                            System.out.print("Cantidad a restar: ");
                                            int cantRestar = scan.nextInt();
                                            scan.nextLine();
                                            invRestar.restarStock(cantRestar);
                                            break;
                                        }
                                        case 0:
                                            System.out.println("Regresando al menú principal...");
                                            break;
                                        case 9:
                                            opcion = -99;
                                            break;
                                        default:
                                            System.out.println("Opción no válida. Por favor, seleccione una opción del menú.");
                                            break;
                                    }
                                } while (opcion != 0 && opcion != -99);
                                if (opcion == -99 || opcion == 0) {
                                    opcion = -1;
                                }
                                break;
                            case 2:
                                System.out.println("Opción en proceso(a futuro), regresando...");
                                break;
                            case 0:
                                System.out.println("Regresando al menú principal...");
                                break;
                            case 9:
                                opcion = -99;
                                break;
                            default:
                                System.out.println("Opción no válida. Por favor, seleccione una opción del menú.");
                                break;
                        }
                    } while (opcion != 0 && opcion != -99);
                    if (opcion == -99 || opcion == 0) {
                        opcion = -1;
                    }
                    break;

                case 6:
                    System.out.println("Opcion en proceso(a futuro), regresando al menú...");
                    break;

                case 0:
                    System.out.println("Saliendo del sistema...");
                    break;
                default:
                    System.out.println("Opción no válida. Por favor, seleccione una opción del menú.");
                    break;
            }
        } while (opcion != 0);
        scan.close();
    }

    //busca un cliente por número, devuelve null si no existe
    /*static Cliente buscarCliente(Cliente primero, String numero) {
        Cliente a = primero;
        while (a != null) {
            if (a.getNumero().equals(numero)) return a;
            a = a.getSiguiente();
        }
        return null;
    }*/

    //quita un cliente de la lista y devuelve el (posiblemente nuevo) primero
    /*static Cliente eliminarCliente(Cliente primero, String numero) {
        if (primero == null) return null;
        if (primero.getNumero().equals(numero)) return primero.getSiguiente();
        Cliente a = primero;
        while (a.getSiguiente() != null) {
            if (a.getSiguiente().getNumero().equals(numero)) {
                a.setSiguiente(a.getSiguiente().getSiguiente());
                return primero;
            }
            a = a.getSiguiente();
        }
        return primero;
    }*/

    //busca un producto por nombre (sin importar mayúsculas)
    /*static InventarioProductos buscarProducto(InventarioProductos primero, String nombre) {
        InventarioProductos a = primero;
        while (a != null) {
            if (a.getProducto().getNombre().equalsIgnoreCase(nombre.trim())) return a;
            a = a.getSiguiente();
        }
        return null;
    }

    //quita un producto de la lista y devuelve el (posiblemente nuevo) primero
    static InventarioProductos eliminarProducto(InventarioProductos primero, String nombre) {
        if (primero == null) return null;
        if (primero.getProducto().getNombre().equalsIgnoreCase(nombre.trim())) return primero.getSiguiente();
        InventarioProductos a = primero;
        while (a.getSiguiente() != null) {
            if (a.getSiguiente().getProducto().getNombre().equalsIgnoreCase(nombre.trim())) {
                a.setSiguiente(a.getSiguiente().getSiguiente());
                return primero;
            }
            a = a.getSiguiente();
        }
        return primero;
    }*/
}
