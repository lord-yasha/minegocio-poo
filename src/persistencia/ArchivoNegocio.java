package persistencia;

import java.io.IOException;
import java.io.ObjectInputFilter;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.channels.OverlappingFileLockException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import servicio.Negocio;

public class ArchivoNegocio implements AutoCloseable {
    private final Path archivo;
    private final FileChannel canal;

    public ArchivoNegocio(Path carpeta) throws IOException {
        Files.createDirectories(carpeta);
        archivo = carpeta.resolve("negocio.dat");
        // Solo una ventana puede modificar los datos de esta carpeta a la vez.
        canal = FileChannel.open(carpeta.resolve("negocio.lock"), StandardOpenOption.CREATE, StandardOpenOption.WRITE);
        try {
            FileLock bloqueo = canal.tryLock();
            if (bloqueo == null) throw new IOException("El negocio ya está abierto en otra ventana.");
        } catch (OverlappingFileLockException error) {
            canal.close();
            throw new IOException("El negocio ya está abierto en otra ventana.", error);
        } catch (IOException error) {
            canal.close();
            throw error;
        }
    }

    public Negocio cargar() throws IOException {
        try (ObjectInputStream entrada = new ObjectInputStream(Files.newInputStream(archivo))) {
            // Al leer el archivo, permitimos las clases que usamos para guardar los datos del negocio.
            entrada.setObjectInputFilter(ObjectInputFilter.Config.createFilter(
                    "modelo.*;servicio.Negocio;servicio.Caja;servicio.InventarioPrimo;java.lang.String;java.lang.Number;java.lang.Double;java.util.ArrayList;java.util.LinkedHashMap;java.util.HashMap;!*"));
            Object contenido = entrada.readObject();
            if (!(contenido instanceof Negocio)) throw new IOException("El archivo no contiene un negocio.");
            return (Negocio) contenido;
        } catch (NoSuchFileException error) {
            // La primera vez todavía no hay archivo, así que empezamos con un negocio vacío.
            return new Negocio();
        } catch (ClassNotFoundException error) {
            throw new IOException("No se reconoce el formato del archivo.", error);
        }
    }

    public void guardar(Negocio negocio) throws IOException {
        // Reemplazamos el archivo anterior solo después de escribir la copia completa.
        Path temporal = Files.createTempFile(archivo.getParent(), "negocio-", ".tmp");
        try {
            try (ObjectOutputStream salida = new ObjectOutputStream(Files.newOutputStream(temporal))) {
                // Guardamos el negocio completo para conservar también la relación entre cada pedido y sus productos.
                salida.writeObject(negocio);
            }
            Files.move(temporal, archivo, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temporal);
        }
    }

    @Override
    public void close() throws IOException {
        canal.close();
    }
}
