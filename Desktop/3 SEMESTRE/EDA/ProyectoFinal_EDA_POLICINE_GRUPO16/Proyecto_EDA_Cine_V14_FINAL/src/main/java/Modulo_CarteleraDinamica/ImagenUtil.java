package Modulo_CarteleraDinamica;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import javafx.scene.image.Image;

/**
 * Utilidad para gestionar las imágenes (posters) de las películas.
 * Copia la imagen elegida por el administrador desde su computador
 * hacia una carpeta persistente de la aplicación, para que la ruta
 * siga siendo válida aunque el archivo original se mueva o se borre.
 *
 * También permite cargar imágenes ya incluidas dentro del proyecto
 * (carpeta src/main/resources/imagenes), útil para asignar posters
 * a las películas precargadas por código en App.java.
 *
 * @author ODG-ISC
 */
public class ImagenUtil {

    // Carpeta donde se guardan las copias de los posters elegidos por el admin en tiempo de ejecución.
    private static final String CARPETA_IMAGENES =
            System.getProperty("user.home") + File.separator +
            ".policine" + File.separator + "imagenes";

    /**
     * Copia el archivo de imagen original hacia la carpeta persistente
     * de la app, usando el id de la película como nombre de archivo.
     *
     * @param origen      archivo de imagen seleccionado por el usuario
     * @param idPelicula  id de la película (usado para nombrar el archivo)
     * @return la ruta absoluta del archivo copiado, o null si falló
     */
    public static String guardarImagenPelicula(File origen, String idPelicula) {
        if (origen == null || !origen.exists()) return null;
        try {
            File carpeta = new File(CARPETA_IMAGENES);
            if (!carpeta.exists()) carpeta.mkdirs();

            String nombreOriginal = origen.getName();
            String extension = "";
            int idx = nombreOriginal.lastIndexOf('.');
            if (idx >= 0) extension = nombreOriginal.substring(idx);

            Path destino = new File(carpeta, idPelicula + extension).toPath();
            Files.copy(origen.toPath(), destino, StandardCopyOption.REPLACE_EXISTING);
            return destino.toAbsolutePath().toString();
        } catch (IOException e) {
            System.out.println("No se pudo guardar la imagen: " + e.getMessage());
            return null;
        }
    }

    /**
     * Carga una imagen (poster) de forma segura, ya sea desde:
     *  - un recurso empaquetado en el proyecto: la ruta empieza con "/",
     *    ej. "/imagenes/dune.jpg" (busca en src/main/resources/imagenes/dune.jpg)
     *  - un archivo del disco (ruta absoluta), ej. las copiadas por
     *    guardarImagenPelicula() o elegidas directamente por el usuario.
     *
     * @return la Image cargada, o null si la ruta es inválida o el archivo no existe.
     */
    public static Image cargarImagen(String ruta, double ancho, double alto) {
        if (ruta == null || ruta.isEmpty()) return null;
        try {
            if (ruta.startsWith("/")) {
                // Recurso dentro del proyecto (classpath)
                InputStream in = ImagenUtil.class.getResourceAsStream(ruta);
                if (in == null) return null;
                return new Image(in, ancho, alto, false, true);
            } else {
                // Archivo en el disco
                File f = new File(ruta);
                if (!f.exists()) return null;
                return new Image(f.toURI().toString(), ancho, alto, false, true);
            }
        } catch (Exception e) {
            return null;
        }
    }
}
