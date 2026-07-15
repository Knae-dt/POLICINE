package Controladores;

import Modulo_FilaVirtual.Usuario;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LoginUsuarioControlador {

    private static final String USUARIO_ADMIN     = "Admin123";
    private static final String CONTRASENA_ADMIN  = "1234";

    @FXML private TextField     campoNombre;
    @FXML private TextField     campoEmail;
    @FXML private Label         lblPassword;
    @FXML private PasswordField campoPassword;
    @FXML private Label         lblError;

    @FXML
    private void initialize() {
        campoNombre.textProperty().addListener((obs, oldVal, newVal) -> actualizarModo(newVal));
    }

    // Muestra/oculta el campo de contraseña y bloquea el correo si el usuario es Admin123
    private void actualizarModo(String nombre) {
        boolean esAdmin = USUARIO_ADMIN.equals(nombre.trim());

        lblPassword.setVisible(esAdmin);
        lblPassword.setManaged(esAdmin);
        campoPassword.setVisible(esAdmin);
        campoPassword.setManaged(esAdmin);

        campoEmail.setDisable(esAdmin);
        if (esAdmin) {
            campoEmail.clear();
        } else {
            campoPassword.clear();
        }
        lblError.setText("");
    }

    @FXML
    private void onIngresar() throws Exception {
        String nombre = campoNombre.getText().trim();

        if (USUARIO_ADMIN.equals(nombre)) {
            String pass = campoPassword.getText().trim();
            if (pass.isEmpty()) {
                lblError.setText("Ingresa la contraseña de administrador.");
                return;
            }
            if (!pass.equals(CONTRASENA_ADMIN)) {
                lblError.setText("Credenciales incorrectas. Intenta de nuevo.");
                campoPassword.clear();
                return;
            }
            App.usuarioActual = null;
            App.cambiarVista("/vistas/PantallaAdmin.fxml");
            return;
        }

        String email = campoEmail.getText().trim();

        if (nombre.isEmpty() || email.isEmpty()) {
            lblError.setText("Por favor ingresa tu nombre y correo.");
            return;
        }
        if (!email.contains("@")) {
            lblError.setText("Correo no válido. Debe contener '@'.");
            return;
        }

        Usuario u = new Usuario(nombre, email);
        App.usuarioActual = u;
        boolean encolado = App.controladorTrafico.agregarUsuario(u);
        if (!encolado) {
            lblError.setText("La fila está llena. Intenta más tarde.");
            return;
        }
        App.cambiarVista("/vistas/PantallaUsuario.fxml");
    }

    @FXML
    private void onVolver() throws Exception {
        App.cambiarVista("/vistas/PantallaBienvenida.fxml");
    }
}
