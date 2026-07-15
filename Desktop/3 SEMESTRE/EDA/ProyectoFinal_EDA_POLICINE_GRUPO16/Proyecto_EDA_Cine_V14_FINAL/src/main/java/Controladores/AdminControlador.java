package Controladores;

import Modulo_AsignacionInteligente.GestorReserva;
import Modulo_CarteleraDinamica.ImagenUtil;
import Modulo_CarteleraDinamica.Pelicula;
import java.io.File;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;

public class AdminControlador {

    @FXML private TableView<Pelicula>              tablaPeliculas;
    @FXML private TableColumn<Pelicula, Void>       colImagen;
    @FXML private TableColumn<Pelicula, String>     colTitulo;
    @FXML private TableColumn<Pelicula, Double>     colRating;
    @FXML private TableColumn<Pelicula, String>     colDisponibilidad;
    @FXML private TextField                         campoTitulo;
    @FXML private TextField                         campoRating;
    @FXML private ImageView                         imgPreview;
    @FXML private Label                              lblImagenSeleccionada;
    @FXML private Label                              lblResumen;

    private ObservableList<Pelicula> datosPeliculas = FXCollections.observableArrayList();
    private File archivoImagenSeleccionada = null;

    @FXML
    public void initialize() {
        colTitulo.setCellValueFactory(c ->
            new javafx.beans.property.SimpleStringProperty(c.getValue().getTitulo()));
        colRating.setCellValueFactory(c ->
            new javafx.beans.property.SimpleDoubleProperty(
                c.getValue().getRating()).asObject());
        colDisponibilidad.setCellValueFactory(c -> {
            GestorReserva sala = App.salasPorPelicula.get(c.getValue().getIdPelicula());
            if (sala == null) return new javafx.beans.property.SimpleStringProperty("—");
            return new javafx.beans.property.SimpleStringProperty(
                sala.getAsientosLibres() + " / " + sala.getTotalAsientos() + " libres");
        });

        colImagen.setCellFactory(col -> new TableCell<Pelicula, Void>() {
            private final ImageView iv = new ImageView();
            {
                iv.setFitWidth(36);
                iv.setFitHeight(50);
                iv.setPreserveRatio(false);
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getTableRow() == null || getTableRow().getItem() == null) {
                    setGraphic(null);
                    return;
                }
                Pelicula p = (Pelicula) getTableRow().getItem();
                Image img = cargarImagen(p.getRutaImagen(), 36, 50);
                if (img != null) {
                    iv.setImage(img);
                    setGraphic(iv);
                } else {
                    setGraphic(null);
                }
            }
        });

        refrescarTabla();
    }

    @FXML
    private void onAsignarImagenSeleccionada() {
        Pelicula seleccionada = tablaPeliculas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            lblResumen.setText("⚠ Primero selecciona una película en la tabla.");
            return;
        }
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Selecciona la imagen (poster) para: " + seleccionada.getTitulo());
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(
            "Imágenes", "*.png", "*.jpg", "*.jpeg", "*.gif", "*.bmp"));
        File elegido = chooser.showOpenDialog(App.ventanaPrincipal);
        if (elegido == null) return;

        String rutaGuardada = ImagenUtil.guardarImagenPelicula(elegido, seleccionada.getIdPelicula());
        if (rutaGuardada == null) {
            lblResumen.setText("⚠ No se pudo guardar la imagen seleccionada.");
            return;
        }
        seleccionada.setRutaImagen(rutaGuardada);
        tablaPeliculas.refresh();
        lblResumen.setText("✅ Imagen asignada a \"" + seleccionada.getTitulo() + "\".");
    }

    @FXML
    private void onSeleccionarImagen() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Selecciona la imagen (poster) de la película");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(
            "Imágenes", "*.png", "*.jpg", "*.jpeg", "*.gif", "*.bmp"));
        File elegido = chooser.showOpenDialog(App.ventanaPrincipal);
        if (elegido != null) {
            archivoImagenSeleccionada = elegido;
            imgPreview.setImage(cargarImagen(elegido.getAbsolutePath(), 40, 56));
            lblImagenSeleccionada.setText("Imagen: " + elegido.getName());
        }
    }

    @FXML
    private void onAgregar() {
        String titulo    = campoTitulo.getText().trim();
        String ratingStr = campoRating.getText().trim();
        if (titulo.isEmpty() || ratingStr.isEmpty()) {
            lblResumen.setText("⚠ Completa título y rating.");
            return;
        }
        try {
            double rating = Double.parseDouble(ratingStr);
            String id = "P" + (App.cartelera.obtenerCantidad() + 1);

            // Si se eligió una imagen, se copia a la carpeta persistente de la app
            String rutaImagenGuardada = null;
            if (archivoImagenSeleccionada != null) {
                rutaImagenGuardada = ImagenUtil.guardarImagenPelicula(archivoImagenSeleccionada, id);
            }

            Pelicula nueva = new Pelicula(id, titulo, rating, rutaImagenGuardada);
            App.cartelera.agregarPelicula(nueva);
            // Crear sala para la nueva película
            App.salasPorPelicula.put(id,
                new GestorReserva(
                    new Modulo_AsignacionInteligente.Sala("Sala - " + titulo, 5, 8)));
            App.cartelera.ordenarPeliculasPorRating();
            refrescarTabla();
            campoTitulo.clear();
            campoRating.clear();
            archivoImagenSeleccionada = null;
            imgPreview.setImage(null);
            lblImagenSeleccionada.setText("Sin imagen seleccionada");
            lblResumen.setText("✅ Película agregada y sala creada.");
        } catch (NumberFormatException e) {
            lblResumen.setText("⚠ El rating debe ser un número (ej: 8.5).");
        }
    }

    @FXML
    private void onEliminar() {
        Pelicula seleccionada = tablaPeliculas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            lblResumen.setText("⚠ Primero selecciona una película en la tabla.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Eliminar película");
        confirmacion.setHeaderText("¿Eliminar \"" + seleccionada.getTitulo() + "\"?");
        confirmacion.setContentText("Esta acción también elimina su sala y no se puede deshacer.");
        confirmacion.showAndWait().ifPresent(respuesta -> {
            if (respuesta == ButtonType.OK) {
                int indice = App.cartelera.obtenerIndicePorId(seleccionada.getIdPelicula());
                if (indice == -1) {
                    lblResumen.setText("⚠ No se encontró la película en la cartelera.");
                    return;
                }
                App.cartelera.eliminarPelicula(indice);
                App.salasPorPelicula.remove(seleccionada.getIdPelicula());
                refrescarTabla();
                lblResumen.setText("🗑 \"" + seleccionada.getTitulo() + "\" eliminada.");
            }
        });
    }

    /** Carga una imagen (recurso del proyecto o archivo del disco) de forma segura. */
    private Image cargarImagen(String ruta, double ancho, double alto) {
        return ImagenUtil.cargarImagen(ruta, ancho, alto);
    }

    @FXML
    private void onOrdenar() {
        App.cartelera.ordenarPeliculasPorRating();
        refrescarTabla();
        lblResumen.setText("Cartelera reordenada por rating.");
    }

    @FXML
    private void onCerrarSesion() throws Exception {
        App.cambiarVista("/vistas/PantallaBienvenida.fxml");
    }

    private void refrescarTabla() {
        datosPeliculas.clear();
        for (int i = 0; i < App.cartelera.obtenerCantidad(); i++)
            datosPeliculas.add(App.cartelera.obtenerPelicula(i));
        tablaPeliculas.setItems(datosPeliculas);
    }
}
