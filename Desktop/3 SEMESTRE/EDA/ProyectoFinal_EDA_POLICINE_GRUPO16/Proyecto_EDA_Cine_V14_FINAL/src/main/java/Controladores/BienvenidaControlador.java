package Controladores;

import javafx.fxml.FXML;
import javafx.scene.control.Button;

public class BienvenidaControlador {

    @FXML
    private void onIniciarSesion() throws Exception {
        App.cambiarVista("/vistas/LoginUsuario.fxml");
    }

    // Efectos hover para el botón Usuario
    @FXML
    private void onHoverUsuario(javafx.scene.input.MouseEvent e) {
        Button btn = (Button) e.getSource();
        btn.setStyle(btn.getStyle()
            .replace("-fx-background-color: #e94560;", "-fx-background-color: #ff6680;")
            .replace("dropshadow(gaussian, #e94560, 12, 0.4", "dropshadow(gaussian, #e94560, 18, 0.6"));
    }

    @FXML
    private void onExitUsuario(javafx.scene.input.MouseEvent e) {
        Button btn = (Button) e.getSource();
        btn.setStyle(btn.getStyle()
            .replace("-fx-background-color: #ff6680;", "-fx-background-color: #e94560;")
            .replace("dropshadow(gaussian, #e94560, 18, 0.6", "dropshadow(gaussian, #e94560, 12, 0.4"));
    }

}
