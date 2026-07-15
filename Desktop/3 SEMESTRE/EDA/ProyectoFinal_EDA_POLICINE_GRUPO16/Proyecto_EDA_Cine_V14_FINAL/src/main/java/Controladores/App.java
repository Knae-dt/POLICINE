package Controladores;

import Modulo_AsignacionInteligente.GestorReserva;
import Modulo_AsignacionInteligente.Sala;
import Modulo_CarteleraDinamica.MotorCartelera;
import Modulo_CarteleraDinamica.Pelicula;
import Modulo_FilaVirtual.ControladorTrafico;
import Modulo_FilaVirtual.Usuario;
import java.util.HashMap;
import java.util.Map;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    public static Stage              ventanaPrincipal;
    public static ControladorTrafico controladorTrafico = new ControladorTrafico(10);
    public static MotorCartelera     cartelera          = new MotorCartelera(20);
    public static Usuario            usuarioActual      = null;
    public static Pelicula           peliculaSeleccionada  = null;
    public static String[]           asientosParaPagar    = null;
    public static String[]           datosPago            = null;

    // Una sala (GestorReserva) por película, indexada por idPelicula
    public static Map<String, GestorReserva> salasPorPelicula = new HashMap<>();

    static {
        Pelicula[] peliculas = {
            new Pelicula("P1", "Dune: Parte Tres",  8.7, "/imagenes/dune.jpg"),
            new Pelicula("P2", "Zootopia 2",        7.9, "/imagenes/zootopia.jpg"),
            new Pelicula("P3", "Avatar 3",          9.1, "/imagenes/avatar.jpg"),
            new Pelicula("P4", "Toy Story 5",       6.8, "/imagenes/toystory.jpg"),
            new Pelicula("P5", "Joker: Folie",      8.2, "/imagenes/joker.jpg")
        };
        for (Pelicula p : peliculas) {
            cartelera.agregarPelicula(p);
            // Cada película tiene su propia sala 5x8 = 40 asientos
            salasPorPelicula.put(p.getIdPelicula(),
                new GestorReserva(new Sala(
                    "Sala - " + p.getTitulo(), 5, 8)));
        }
        cartelera.ordenarPeliculasPorRating();
    }

    public static GestorReserva getSalaActual() {
        if (peliculaSeleccionada == null) return null;
        return salasPorPelicula.get(peliculaSeleccionada.getIdPelicula());
    }

    @Override
    public void start(Stage stage) throws Exception {
        ventanaPrincipal = stage;
        cambiarVista("/vistas/PantallaBienvenida.fxml");
        stage.setTitle("PoliCine — Sistema de Reservas");
        stage.show();
    }

    public static void cambiarVista(String fxmlPath) throws Exception {
        FXMLLoader loader = new FXMLLoader(App.class.getResource(fxmlPath));
        Scene scene = new Scene(loader.load());
        ventanaPrincipal.setScene(scene);
        ventanaPrincipal.sizeToScene();
    }

    public static void main(String[] args) { launch(args); }
}
