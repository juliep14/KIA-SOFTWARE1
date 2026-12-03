
package edu.unicauca.concesionaria.ui.view;

import edu.unicauca.concesionaria.Service.UserRegistrationService;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public class RegisterView {

    private final VBox root = new VBox();

    public RegisterView(
            UserRegistrationService registrationService,
            Runnable onBackToLogin) {

        Label title = new Label("KIA Concesionaria");
        title.getStyleClass().add("login-title");

        Label subtitle = new Label("Registro autorizado");
        subtitle.getStyleClass().add("login-subtitle");

        TextField txtInvitation = new TextField();
        txtInvitation.setPromptText("Código de invitación");

        TextField txtUsername = new TextField();
        txtUsername.setPromptText("Crea tu nombre de usuario");

        PasswordField txtPassword = new PasswordField();
        txtPassword.setPromptText("Crea tu contraseña");

        PasswordField txtConfirm = new PasswordField();
        txtConfirm.setPromptText("Confirma tu contraseña");

        txtInvitation.getStyleClass().add("login-field");
        txtUsername.getStyleClass().add("login-field");
        txtPassword.getStyleClass().add("login-field");
        txtConfirm.getStyleClass().add("login-field");

        Button btnRegister = new Button("Crear cuenta");
        btnRegister.getStyleClass().add("login-primary");
        btnRegister.setMaxWidth(Double.MAX_VALUE);
        btnRegister.setPrefHeight(42);

        Button btnBack = new Button("Volver al inicio de sesión");
        btnBack.getStyleClass().add("login-secondary");
        btnBack.setMaxWidth(Double.MAX_VALUE);
        btnBack.setPrefHeight(42);

        Label lblMessage = new Label();
        lblMessage.getStyleClass().add("login-error");
        lblMessage.setWrapText(true);

        VBox card = new VBox(13);

        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(28));
        card.setMaxWidth(390);

        card.getStyleClass().add("login-card");

        card.getChildren().addAll(
                title,
                subtitle,
                txtInvitation,
                txtUsername,
                txtPassword,
                txtConfirm,
                btnRegister,
                btnBack,
                lblMessage
        );

        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(22));
        root.getStyleClass().add("login-root");
        root.getChildren().add(card);

        btnRegister.setDefaultButton(true);

        btnRegister.setOnAction(event -> {

            String invitation = txtInvitation.getText().trim();
            String username = txtUsername.getText().trim();
            String password = txtPassword.getText();
            String confirmation = txtConfirm.getText();

            if (invitation.isEmpty() ||
                    username.isEmpty() ||
                    password.isEmpty() ||
                    confirmation.isEmpty()) {

                lblMessage.setText(
                        "Complete todos los campos");
                return;
            }

            if (!password.equals(confirmation)) {
                lblMessage.setText(
                        "Las contraseñas no coinciden");
                return;
            }

            if (password.length() < 8) {
                lblMessage.setText(
                        "La contraseña debe tener al menos 8 caracteres");
                return;
            }

            try {

                registrationService.opRegisterWithInvitation(
                        invitation,
                        username,
                        password
                );

                txtInvitation.clear();
                txtPassword.clear();
                txtConfirm.clear();

                javafx.scene.control.Alert alert =
                        new javafx.scene.control.Alert(
                                javafx.scene.control.Alert.AlertType.INFORMATION
                        );
                
                // Aplicar el CSS del proyecto KIA
                    alert.getDialogPane().getStylesheets().add(
                            getClass().getResource("/styles/dark-purple.css")
                                    .toExternalForm()
                    );

                    alert.getDialogPane().getStyleClass().add("kia-dialog");

                    // Eliminar el icono azul predeterminado
                    alert.setGraphic(null);

                alert.setTitle("KIA Concesionaria");
                alert.setHeaderText("Cuenta creada correctamente");
                alert.setContentText(
                        "Ya puedes iniciar sesión con tu usuario y contraseña.");

                alert.showAndWait();

                onBackToLogin.run();

            } catch (IllegalArgumentException e) {

                lblMessage.setText(e.getMessage());

            } catch (Exception e) {

                lblMessage.setText(
                        "No fue posible crear la cuenta. Intenta nuevamente.");

            }
        });

        btnBack.setOnAction(event -> {
            txtPassword.clear();
            txtConfirm.clear();
            onBackToLogin.run();
        });
    }

    public VBox getRoot() {
        return root;
    }
}
