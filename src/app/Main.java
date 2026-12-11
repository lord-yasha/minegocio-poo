package app;

import java.io.IOException;
import java.nio.file.Path;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import persistencia.ArchivoNegocio;
import servicio.Negocio;

public class Main {

    public static void main(String[] args) {
        // Abrimos la ventana en el mismo hilo que Swing usa para atender los botones.
        SwingUtilities.invokeLater(() -> {
            try {
                ArchivoNegocio archivo = new ArchivoNegocio(Path.of("datos"));
                Negocio negocio;
                try {
                    // Primero recuperamos los datos para que todas las pantallas usen el mismo negocio.
                    negocio = archivo.cargar();
                } catch (IOException error) {
                    archivo.close();
                    throw error;
                }
                VentanaPrincipal ventana = new VentanaPrincipal(negocio, archivo);
                ventana.setVisible(true);
            } catch (IOException error) {
                JOptionPane.showMessageDialog(null, "No se pudo abrir el negocio.\n" + error,
                        "MiNegocio", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
