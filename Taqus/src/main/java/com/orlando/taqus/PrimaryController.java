package com.orlando.taqus;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.stage.Stage;

public class PrimaryController {

    @FXML
    private Label txtTest;
    @FXML
    private TextField txtUsername;
    @FXML
    private PasswordField txtPassword;
    @FXML
    private Label lblMensaje;
    @FXML
    private Button primaryButton;

    @FXML    private void iniciarSesion() {
        Stage stage = (Stage) primaryButton.getScene().getWindow();
        stage.setTitle("Tacos Los Taqus");
        String username=txtUsername.getText().trim();
        String password=txtPassword.getText().trim();
        if (username.isEmpty() || password.isEmpty()) {
            lblMensaje.setText("Completa usuario y contrasenia");
            return;
        }
        String sql = "select tipo from Usuario where username=? and password=?";
        BDConexion bd = new BDConexion();
        try (Connection conn = bd.conectar(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String tipo = rs.getString("tipo").trim().toUpperCase();
                    if ("ADMIN".equals(tipo)) {
                        abrirVista("admin.fxml", "Tacos Los Taqus - Administración", username);
                    } else {
                        abrirVista("empleado.fxml", "Tacos Los Taqus - Punto de Venta", username);
                    }
                } else {
                    lblMensaje.setText("Credenciales incorrectas.");
                }
            }
        } catch (SQLException ex) {
            lblMensaje.setText("Error de BD: " + ex.getMessage());
        } catch (IOException ex) {
            lblMensaje.setText("Error al cargar vista: " + ex.getMessage());
        } finally {
            bd.desconectar();
        }
    }

    private void abrirVista(String fxmlName, String titulo, String username) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/orlando/taqus/" + fxmlName));
        Parent root = loader.load();
        if ("empleado.fxml".equals(fxmlName)) {
            EmpleadoController empCtrl = loader.getController();
            if (empCtrl!=null) {
                empCtrl.setUsuarioSesion(username); //para empleado
            }
        }
        Stage stage = (Stage) primaryButton.getScene().getWindow();
        InputStream iconStream = getClass().getResourceAsStream("/Taqus512.png");
        if (iconStream!=null) {
            stage.getIcons().add(new Image(iconStream));
        }
        stage.setTitle(titulo);
        stage.setScene(new Scene(root));
        stage.centerOnScreen();
    }
}
