package Controladores;

import Modulo_AsignacionInteligente.Asiento;
import Modulo_AsignacionInteligente.GestorReserva;
import Modulo_CarteleraDinamica.Pelicula;
import javafx.animation.FadeTransition;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

public class UsuarioControlador {

    // Top
    @FXML private Label  lblBienvenida;
    @FXML private Label  lblPosicion;
    @FXML private Label  lblCapacidad;

    // Cartelera
    @FXML private ListView<Pelicula> listaCartelera;
    @FXML private Label              lblPeliculaSeleccionada;

    // Asientos
    @FXML private GridPane         gridAsientos;
    @FXML private Spinner<Integer> spinnerBoletos;
    @FXML private Label            lblAsientosAsignados;
    @FXML private Label            lblCuentaRegresiva;
    @FXML private Button           btnConfirmar;
    @FXML private Button           btnCancelar;
    @FXML private Button           btnBuscar;
    @FXML private Button           btnElegirManual;
    @FXML private Button           btnAceptarSugerencia;
    @FXML private Label            lblLibres;

    private String[] asientosBloqueados = null; // selección lista para pagar (sugerida y aceptada, o manual completa)
    private String[] sugerenciaActual   = null; // sugerencia de asientos contiguos pendiente de decisión
    private boolean  modoManual         = false;
    private int      cantidadRequerida  = 1;
    private final java.util.List<String> seleccionManual = new java.util.ArrayList<>();

    private Timeline  cuentaRegresiva    = null;
    private int       segundosRestantes  = 300;

    @FXML
    public void initialize() {
        lblBienvenida.setText("Bienvenido, " +
            (App.usuarioActual != null ? App.usuarioActual.getNombre() : ""));

        actualizarPosicion();

        // Cargar cartelera — clic selecciona película y carga su sala
        for (int i = 0; i < App.cartelera.obtenerCantidad(); i++) {
            listaCartelera.getItems().add(App.cartelera.obtenerPelicula(i));
        }

        // Celda personalizada: muestra el poster (o un placeholder) junto al título y rating
        listaCartelera.setCellFactory(lv -> new ListCell<Pelicula>() {
            private final ImageView imageView = new ImageView();
            private final Label lblTitulo = new Label();
            private final Label lblRatingCelda = new Label();
            private final VBox textoBox = new VBox(3, lblTitulo, lblRatingCelda);
            private final StackPane placeholder = new StackPane();
            private final HBox contenido = new HBox(10);

            {
                imageView.setFitWidth(50);
                imageView.setFitHeight(70);
                imageView.setPreserveRatio(false);

                Rectangle fondo = new Rectangle(50, 70);
                fondo.setArcWidth(6);
                fondo.setArcHeight(6);
                fondo.setFill(Color.web("#0f3460"));
                Label icono = new Label("🎬");
                icono.setStyle("-fx-font-size:20px;");
                placeholder.getChildren().addAll(fondo, icono);

                lblTitulo.setStyle("-fx-text-fill:white; -fx-font-weight:bold; -fx-font-size:12px;");
                lblTitulo.setWrapText(true);
                lblTitulo.setMaxWidth(140);
                lblRatingCelda.setStyle("-fx-text-fill:#FFC107; -fx-font-size:11px;");

                textoBox.setAlignment(Pos.CENTER_LEFT);
                contenido.setAlignment(Pos.CENTER_LEFT);
            }

            @Override
            protected void updateItem(Pelicula p, boolean empty) {
                super.updateItem(p, empty);
                if (empty || p == null) {
                    setGraphic(null);
                    setText(null);
                    return;
                }
                Image img = cargarImagen(p.getRutaImagen(), 50, 70);
                contenido.getChildren().clear();
                if (img != null) {
                    imageView.setImage(img);
                    contenido.getChildren().add(imageView);
                } else {
                    contenido.getChildren().add(placeholder);
                }
                lblTitulo.setText(p.getTitulo());
                lblRatingCelda.setText("★ " + p.getRating());
                contenido.getChildren().add(textoBox);
                setGraphic(contenido);
                setText(null);
            }
        });

        listaCartelera.setOnMouseClicked(e -> {
            Pelicula p = listaCartelera.getSelectionModel().getSelectedItem();
            if (p == null) return;
            // Liberar cualquier selección/sugerencia previa (de la película anterior)
            limpiarSeleccionActual();
            App.peliculaSeleccionada = p;
            lblPeliculaSeleccionada.setText("🎬 " + p.getTitulo() + "  ★" + p.getRating());
            GestorReserva sala = App.getSalaActual();
            lblLibres.setText("Asientos libres: " + sala.getAsientosLibres()
                + " / " + sala.getTotalAsientos());
            lblAsientosAsignados.setText("Elige \"Sugerir asientos\" o selecciona tú mismo en el mapa.");
            btnConfirmar.setDisable(true);
            btnCancelar.setDisable(true);
            dibujarAsientos();
        });

        spinnerBoletos.setValueFactory(
            new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 10, 1));

        btnConfirmar.setDisable(true);
        btnCancelar.setDisable(true);
        btnAceptarSugerencia.setVisible(false);
        btnAceptarSugerencia.setManaged(false);
    }

    @FXML
    private void onBuscarAsientos() {
        if (App.peliculaSeleccionada == null) {
            lblAsientosAsignados.setText("⚠ Primero selecciona una película.");
            return;
        }
        int cantidad = spinnerBoletos.getValue();
        String email = App.usuarioActual.getEmail();
        GestorReserva sala = App.getSalaActual();

        // Cualquier selección/sugerencia previa queda descartada
        limpiarSeleccionActual();
        cantidadRequerida = cantidad;

        sugerenciaActual = sala.bloquearContiguos(cantidad, email);
        dibujarAsientos();

        if (sugerenciaActual == null) {
            lblAsientosAsignados.setText(
                "⚠ No hay " + cantidad + " asientos contiguos disponibles. "
                + "Puedes elegir tus propios asientos en el mapa.");
            btnAceptarSugerencia.setVisible(false);
            btnAceptarSugerencia.setManaged(false);
        } else {
            lblAsientosAsignados.setText(
                "💡 Sugerencia: " + String.join(", ", sugerenciaActual)
                + "  — ¿La aceptas o prefieres elegir otros asientos?");
            lblLibres.setText("Asientos libres: " + sala.getAsientosLibres()
                + " / " + sala.getTotalAsientos());
            btnAceptarSugerencia.setVisible(true);
            btnAceptarSugerencia.setManaged(true);
        }
        btnConfirmar.setDisable(true);
        btnCancelar.setDisable(true);
    }

    @FXML
    private void onAceptarSugerencia() {
        if (sugerenciaActual == null) return;
        asientosBloqueados = sugerenciaActual;
        sugerenciaActual   = null;

        btnAceptarSugerencia.setVisible(false);
        btnAceptarSugerencia.setManaged(false);

        lblAsientosAsignados.setText(
            "✅ Asientos confirmados: " + String.join(", ", asientosBloqueados));
        btnConfirmar.setDisable(false);
        btnCancelar.setDisable(false);
        iniciarCuentaRegresiva(App.usuarioActual.getEmail());
    }

    @FXML
    private void onElegirManual() {
        if (App.peliculaSeleccionada == null) {
            lblAsientosAsignados.setText("⚠ Primero selecciona una película.");
            return;
        }
        // Descarta cualquier sugerencia o selección previa
        limpiarSeleccionActual();

        modoManual        = true;
        cantidadRequerida = spinnerBoletos.getValue();

        lblAsientosAsignados.setText(
            "🖱 Selecciona " + cantidadRequerida
            + " asiento(s) libres en el mapa (clic para elegir/deseleccionar).");
        btnConfirmar.setDisable(true);
        btnCancelar.setDisable(true);
        dibujarAsientos();
    }

    private void onClicAsiento(Asiento a) {
        if (!modoManual || App.usuarioActual == null) return;
        String email = App.usuarioActual.getEmail();

        if (a.getEstado() == Asiento.Estado.LIBRE) {
            if (seleccionManual.size() >= cantidadRequerida) {
                lblAsientosAsignados.setText(
                    "Ya seleccionaste " + cantidadRequerida + " asiento(s). "
                    + "Deselecciona uno (clic de nuevo) para cambiarlo.");
                return;
            }
            a.bloquear(email);
            seleccionManual.add(a.getIdAsiento());
        } else if (a.getEstado() == Asiento.Estado.BLOQUEADO
                && email.equals(a.getEmailOcupante())
                && seleccionManual.contains(a.getIdAsiento())) {
            a.liberar();
            seleccionManual.remove(a.getIdAsiento());
        } else {
            return; // ocupado, o bloqueado por otro usuario
        }

        if (seleccionManual.size() == cantidadRequerida) {
            asientosBloqueados = seleccionManual.toArray(new String[0]);
            lblAsientosAsignados.setText(
                "✅ Asientos seleccionados: " + String.join(", ", asientosBloqueados));
            btnConfirmar.setDisable(false);
            btnCancelar.setDisable(false);
            iniciarCuentaRegresiva(email);
        } else {
            asientosBloqueados = null;
            detenerCuentaRegresiva();
            lblCuentaRegresiva.setText("");
            lblAsientosAsignados.setText(
                "Seleccionados (" + seleccionManual.size() + "/" + cantidadRequerida + "): "
                + String.join(", ", seleccionManual));
            btnConfirmar.setDisable(true);
            btnCancelar.setDisable(seleccionManual.isEmpty());
        }

        GestorReserva sala = App.getSalaActual();
        lblLibres.setText("Asientos libres: " + sala.getAsientosLibres()
            + " / " + sala.getTotalAsientos());
        dibujarAsientos();
    }

    @FXML
    private void onConfirmarCompra() throws Exception {
        if (asientosBloqueados == null) return;
        detenerCuentaRegresiva();
        // Guardar asientos para PantallaPago y PantallaFactura
        App.asientosParaPagar = asientosBloqueados;
        asientosBloqueados = null;
        modoManual = false;
        seleccionManual.clear();
        App.cambiarVista("/vistas/PantallaPago.fxml");
    }
    @FXML
    private void onCancelarCompra() {
        limpiarSeleccionActual();
        lblAsientosAsignados.setText("Reserva cancelada. Asientos liberados.");
        GestorReserva sala = App.getSalaActual();
        if (sala != null) {
            lblLibres.setText("Asientos libres: " + sala.getAsientosLibres()
                + " / " + sala.getTotalAsientos());
        }
        dibujarAsientos();
    }

    @FXML
    private void onCerrarSesion() throws Exception {
        if (App.peliculaSeleccionada != null && App.usuarioActual != null) {
            App.getSalaActual().liberarBloqueados(App.usuarioActual.getEmail());
            detenerCuentaRegresiva();
        }
        cerrarSesion();
    }

    // ── Helpers ──────────────────────────────────────────────

    /** Descarta cualquier sugerencia/selección (contigua o manual) y libera los asientos bloqueados por el usuario. */
    private void limpiarSeleccionActual() {
        if (App.usuarioActual != null && App.getSalaActual() != null) {
            App.getSalaActual().liberarBloqueados(App.usuarioActual.getEmail());
        }
        detenerCuentaRegresiva();
        lblCuentaRegresiva.setText("");
        asientosBloqueados = null;
        sugerenciaActual   = null;
        modoManual         = false;
        seleccionManual.clear();
        btnAceptarSugerencia.setVisible(false);
        btnAceptarSugerencia.setManaged(false);
        btnConfirmar.setDisable(true);
        btnCancelar.setDisable(true);
    }

    private void cerrarSesion() throws Exception {
        App.controladorTrafico.eliminarUsuario(App.usuarioActual.getEmail());
        App.usuarioActual        = null;
        App.peliculaSeleccionada = null;
        App.cambiarVista("/vistas/PantallaBienvenida.fxml");
    }

    private void actualizarPosicion() {
        int pos = App.controladorTrafico.posicionEnFila(
            App.usuarioActual.getEmail());
        lblPosicion.setText("Posición en fila: " + (pos > 0 ? pos : "—"));
        lblCapacidad.setText("| En espera: " +
            App.controladorTrafico.usuariosEnEspera());
    }

    private void iniciarCuentaRegresiva(String email) {
        segundosRestantes = 300;
        cuentaRegresiva = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            segundosRestantes--;
            int min = segundosRestantes / 60;
            int seg = segundosRestantes % 60;
            lblCuentaRegresiva.setText(
                String.format("⏱ Tiempo para pagar: %02d:%02d", min, seg));
            if (segundosRestantes <= 0) {
                detenerCuentaRegresiva();
                App.getSalaActual().liberarBloqueados(email);
                asientosBloqueados = null;
                sugerenciaActual   = null;
                modoManual         = false;
                seleccionManual.clear();
                btnAceptarSugerencia.setVisible(false);
                btnAceptarSugerencia.setManaged(false);
                lblAsientosAsignados.setText("⚠ Tiempo agotado. Asientos liberados.");
                lblCuentaRegresiva.setText("");
                btnConfirmar.setDisable(true);
                btnCancelar.setDisable(true);
                dibujarAsientos();
            }
        }));
        cuentaRegresiva.setCycleCount(Timeline.INDEFINITE);
        cuentaRegresiva.play();
    }

    private void detenerCuentaRegresiva() {
        if (cuentaRegresiva != null) { cuentaRegresiva.stop(); cuentaRegresiva = null; }
    }

    /** Carga una imagen (recurso del proyecto o archivo del disco) de forma segura. */
    private Image cargarImagen(String ruta, double ancho, double alto) {
        return Modulo_CarteleraDinamica.ImagenUtil.cargarImagen(ruta, ancho, alto);
    }

    private void dibujarAsientos() {
        gridAsientos.getChildren().clear();
        if (App.getSalaActual() == null) return;

        Asiento[] asientos = App.getSalaActual().getAsientos();
        int cols = 8; // 5 filas x 8 columnas

        for (int i = 0; i < asientos.length; i++) {
            Asiento a   = asientos[i];
            int fila    = i / cols;
            int col     = i % cols;

            Rectangle rect = new Rectangle(46, 42);
            rect.setArcWidth(7);
            rect.setArcHeight(7);
            rect.setStroke(Color.web("#444"));
            rect.setStrokeWidth(1.2);

            switch (a.getEstado()) {
                case LIBRE -> {
                    rect.setFill(Color.web("#4CAF50"));
                    rect.setOpacity(0.88);
                }
                case BLOQUEADO -> {
                    rect.setFill(Color.web("#FFC107"));
                    FadeTransition ft = new FadeTransition(Duration.millis(600), rect);
                    ft.setFromValue(1.0);
                    ft.setToValue(0.35);
                    ft.setAutoReverse(true);
                    ft.setCycleCount(javafx.animation.Animation.INDEFINITE);
                    ft.play();
                }
                case OCUPADO -> rect.setFill(Color.web("#F44336"));
            }

            Label lbl = new Label(a.getIdAsiento());
            lbl.setStyle("-fx-font-size:9px; -fx-font-weight:bold; -fx-text-fill:white;");
            lbl.setMouseTransparent(true);

            StackPane celda = new StackPane(rect, lbl);

            boolean seleccionablePorMi =
                a.getEstado() == Asiento.Estado.LIBRE
                || (a.getEstado() == Asiento.Estado.BLOQUEADO
                    && App.usuarioActual != null
                    && App.usuarioActual.getEmail().equals(a.getEmailOcupante())
                    && seleccionManual.contains(a.getIdAsiento()));

            if (modoManual && seleccionablePorMi) {
                celda.setStyle("-fx-cursor: hand;");
                celda.setOnMouseClicked(ev -> onClicAsiento(a));
                // Realce leve al pasar el mouse para indicar que es clickeable
                celda.setOnMouseEntered(ev -> rect.setStroke(Color.web("#e94560")));
                celda.setOnMouseExited(ev -> rect.setStroke(Color.web("#444")));
            }

            gridAsientos.add(celda, col, fila);
        }
    }
}
