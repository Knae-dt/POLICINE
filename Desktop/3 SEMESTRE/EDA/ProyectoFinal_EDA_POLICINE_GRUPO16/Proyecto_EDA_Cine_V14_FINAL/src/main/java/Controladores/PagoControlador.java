package Controladores;

import javafx.fxml.FXML;
import javafx.scene.control.*;

public class PagoControlador {

    @FXML private Label         lblResumenCompra;
    @FXML private ToggleButton  btnCredito;
    @FXML private ToggleButton  btnDebito;
    @FXML private TextField     campoNumTarjeta;
    @FXML private TextField     campoCaducidad;
    @FXML private PasswordField campoCVV;
    @FXML private TextField     campoRazonSocial;
    @FXML private TextField     campoRUC;
    @FXML private TextField     campoEmailFactura;
    @FXML private Label         lblError;

    private String tipoTarjeta = "";

    // Estilos para los toggle buttons
    private static final String ESTILO_ACTIVO =
        "-fx-background-color:#533483; -fx-text-fill:white; " +
        "-fx-background-radius:8; -fx-font-size:13; -fx-cursor:hand;";
    private static final String ESTILO_INACTIVO =
        "-fx-background-color:#0f3460; -fx-text-fill:white; " +
        "-fx-background-radius:8; -fx-font-size:13; -fx-cursor:hand;";

    @FXML
    public void initialize() {
        // Mostrar resumen de la compra en el encabezado
        if (App.peliculaSeleccionada != null && App.asientosParaPagar != null) {
            int boletos = App.asientosParaPagar.length;
            double total = boletos * 5.50;
            lblResumenCompra.setText(
                "🎬 " + App.peliculaSeleccionada.getTitulo()
                + "  ·  " + boletos + " boleto(s)"
                + "  ·  Total: $" + String.format("%.2f", total));
        }
        // Pre-llenar con datos del usuario ya ingresados en login
        if (App.usuarioActual != null) {
            campoEmailFactura.setText(App.usuarioActual.getEmail());
            campoRazonSocial.setText(App.usuarioActual.getNombre());
        }
    }

    @FXML
    private void onTipoTarjeta(javafx.event.ActionEvent e) {
        if (e.getSource() == btnCredito) {
            tipoTarjeta = "Crédito";
            btnCredito.setStyle(ESTILO_ACTIVO);
            btnDebito.setStyle(ESTILO_INACTIVO);
            btnDebito.setSelected(false);
        } else {
            tipoTarjeta = "Débito";
            btnDebito.setStyle(ESTILO_ACTIVO);
            btnCredito.setStyle(ESTILO_INACTIVO);
            btnCredito.setSelected(false);
        }
    }

    @FXML
    private void onPagar() throws Exception {
        // Validaciones
        if (tipoTarjeta.isEmpty()) {
            lblError.setText("⚠ Selecciona el tipo de tarjeta.");
            return;
        }
        String num = campoNumTarjeta.getText().replaceAll("\\s", "");
        if (num.length() != 16 || !num.matches("\\d+")) {
            lblError.setText("⚠ Número de tarjeta inválido (debe tener 16 dígitos).");
            return;
        }
        if (!campoCaducidad.getText().trim().matches("(0[1-9]|1[0-2])/\\d{2}")) {
            lblError.setText("⚠ Fecha de caducidad inválida. Formato: MM/AA");
            return;
        }
        String cvv = campoCVV.getText().trim();
        if (cvv.length() < 3 || !cvv.matches("\\d+")) {
            lblError.setText("⚠ CVV inválido.");
            return;
        }
        if (campoRazonSocial.getText().trim().isEmpty()) {
            lblError.setText("⚠ Ingresa el nombre o razón social.");
            return;
        }
        if (campoRUC.getText().trim().isEmpty()) {
            lblError.setText("⚠ Ingresa el RUC o cédula.");
            return;
        }
        if (!campoEmailFactura.getText().contains("@")) {
            lblError.setText("⚠ Correo inválido.");
            return;
        }

        // Guardar datos para la factura (solo los últimos 4 dígitos de la tarjeta)
        App.datosPago = new String[]{
            tipoTarjeta,
            "•••• •••• •••• " + num.substring(12),
            campoRazonSocial.getText().trim(),
            campoRUC.getText().trim(),
            campoEmailFactura.getText().trim()
        };

        // Confirmar los asientos bloqueados como OCUPADOS en la sala de la película
        App.getSalaActual().confirmarBloqueados(App.usuarioActual.getEmail());

        // Ir a mostrar la factura
        App.cambiarVista("/vistas/PantallaFactura.fxml");
    }

    @FXML
    private void onCancelar() throws Exception {
        // Volver a la pantalla de usuario sin tocar nada de la lógica
        App.cambiarVista("/vistas/PantallaUsuario.fxml");
    }
}
