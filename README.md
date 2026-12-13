# BarrioApp

Proyecto académico de Programación Orientada a Objetos en Java.

## Objetivo

Desarrollar una aplicación sencilla para pequeños negocios,
utilizando una tienda/repostería como caso de ejemplo.

## Estado actual

La aplicación de escritorio administra la operación de Shielle Pastelería y Panadería Artesanal.

- Clientes con teléfono, contacto de respaldo y dirección dentro de cobertura.
- Catálogo de productos regulares, de temporada con descuento y personalizados con recargo.
- Búsqueda por parte del nombre y estantería de 3 filas por 4 columnas. En Productos e inventario, use Buscar o abra Estantería y seleccione una casilla.
- Inventario con reposición, retiro y consulta de unidades.
- Pedidos por cliente y ventas de mostrador. Use Nuevo para abrir un pedido y el selector para consultar otro. Puede añadir productos, cobrar y entregar, o cancelar antes del cobro.
- Historial y consultas de caja por venta, con precios conservados al cobrar.

Los registros usan arreglos en memoria. El negocio admite 100 clientes, 100 productos y 100 pedidos con hasta 100 líneas por pedido. La interfaz gráfica Swing tiene navegación lateral para pedidos, caja, clientes y productos e inventario. Al cerrar la ventana se guardan automáticamente los clientes, productos, existencias, estantería, pedidos y caja en `datos/negocio.dat`. Al abrir la aplicación desde la misma carpeta se recuperan los datos. Si falla el guardado, la ventana permanece abierta para reintentar. Las opciones de materia prima y cálculo de costos están pendientes.

## Cómo ejecutar

Con JDK 17 o superior, abrir la carpeta en Visual Studio Code y ejecutar el método main de `src/app/Main.java`. Desde una terminal en la carpeta del proyecto:

```sh
mkdir -p bin
javac --release 17 -encoding UTF-8 -d bin src/modelo/*.java src/servicio/*.java src/persistencia/*.java src/app/*.java
java -cp bin app.Main
```

## Equipo

Equipo de cuatro integrantes.
Lista de nombres pendiente de completar.