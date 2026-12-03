
package edu.unicauca.concesionaria.ui.view;

import edu.unicauca.concesionaria.Model.clsEmployee;
import edu.unicauca.concesionaria.Service.AuthService;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.util.function.Consumer;

public class LoginView {

    private final VBox root = new VBox();

    private final TextField txtUsername = new TextField();
    private final PasswordField txtPassword = new PasswordField();

    private final Button btnLogin =
            new Button("Iniciar sesión");

    private final Button btnRegister =
            new Button("Registrar usuario");

    private final Label lblMessage = new Label();

    public LoginView(AuthService authService,
                 Consumer<clsEmployee> onLoginSuccess,
                 Runnable onRegister) {

        // Título de la ventana
        Label title = new Label("KIA Concesionaria");
        title.getStyleClass().add("login-title");

        Label subtitle = new Label(
                "Bienvenido al sistema de gestión");
        subtitle.getStyleClass().add("login-subtitle");

        // Campos
        txtUsername.setPromptText("Nombre de usuario");
        txtPassword.setPromptText("Contraseña");

        txtUsername.getStyleClass().add("login-field");
        txtPassword.getStyleClass().add("login-field");

        txtUsername.setPrefHeight(40);
        txtPassword.setPrefHeight(40);

        // Botones
        btnLogin.getStyleClass().add("login-primary");
        btnRegister.getStyleClass().add("login-secondary");

        btnLogin.setPrefHeight(42);
        btnRegister.setPrefHeight(42);

        btnLogin.setMaxWidth(Double.MAX_VALUE);
        btnRegister.setMaxWidth(Double.MAX_VALUE);

        // Mensajes
        lblMessage.getStyleClass().add("login-error");
        lblMessage.setWrapText(true);

        // Contenedor del formulario
        VBox card = new VBox(13);

        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(28));
        card.setMaxWidth(370);

        card.getStyleClass().add("login-card");

        card.getChildren().addAll(
                title,
                subtitle,
                txtUsername,
                txtPassword,
                btnLogin,
                btnRegister,
                lblMessage
        );

        // Fondo principal
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(22));
        root.getStyleClass().add("login-root");
        root.getChildren().add(card);

        // Iniciar sesión
        btnLogin.setDefaultButton(true);

        btnLogin.setOnAction(event -> {

            String username = txtUsername.getText().trim();
            String password = txtPassword.getText();

            if (username.isEmpty() || password.isEmpty()) {
                lblMessage.setText(
                        "Ingrese usuario y contraseña");
                return;
            }

            try {
                clsEmployee employee =
                        authService.opLogin(username, password);

                if (employee == null) {
                    lblMessage.setText(
                            "Usuario o contraseña incorrectos");
                    return;
                }

                txtPassword.clear();
                lblMessage.setText("");

                onLoginSuccess.accept(employee);

            } catch (Exception e) {
                lblMessage.setText(
                        "No se pudo validar el inicio de sesión");
            }
        });

        
        btnRegister.setOnAction(event -> {
                onRegister.run();
            });
    }

    public VBox getRoot() {
        return root;
    }
}
