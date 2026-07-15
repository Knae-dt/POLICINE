package Controladores;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;

public class FacturaControlador {

    @FXML private Label lblNumFactura;
    @FXML private Label lblFecha;
    @FXML private Label lblCliente;
    @FXML private Label lblRUC;
    @FXML private Label lblCorreo;
    @FXML private Label lblPelicula;
    @FXML private Label lblAsientos;
    @FXML private Label lblTipoPago;
    @FXML private Label lblTarjeta;
    @FXML private Label lblTotal;

    @FXML
    public void initialize() {
        lblNumFactura.setText("FAC-" + String.format("%06d", new Random().nextInt(999999)));
        lblFecha.setText(LocalDateTime.now()
            .format(DateTimeFormatter.ofPattern("dd/MM/yyyy  HH:mm:ss")));

        // Datos de pago: [0]=tipo [1]=tarjeta [2]=razonSocial [3]=ruc [4]=email
        if (App.datosPago != null) {
            lblCliente.setText(App.datosPago[2]);
            lblRUC.setText(App.datosPago[3]);
            lblCorreo.setText(App.datosPago[4]);
            lblTipoPago.setText("Tarjeta de " + App.datosPago[0]);
            lblTarjeta.setText(App.datosPago[1]);
        }

        if (App.peliculaSeleccionada != null) {
            lblPelicula.setText(App.peliculaSeleccionada.getTitulo()
                + "  ★" + App.peliculaSeleccionada.getRating());
        }

        if (App.asientosParaPagar != null) {
            lblAsientos.setText(String.join(", ", App.asientosParaPagar));
            double total = App.asientosParaPagar.length * 5.50;
            lblTotal.setText("$" + String.format("%.2f", total));
        }
    }

    @FXML
    private void onFinalizar() throws Exception {
        // Limpiar estado global y volver al inicio
        App.controladorTrafico.eliminarUsuario(App.usuarioActual.getEmail());
        App.usuarioActual        = null;
        App.peliculaSeleccionada = null;
        App.asientosParaPagar    = null;
        App.datosPago            = null;
        App.cambiarVista("/vistas/PantallaBienvenida.fxml");
    }
}
