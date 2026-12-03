
package edu.unicauca.concesionaria.ui.view;

import edu.unicauca.concesionaria.Model.clsEmployee;
import edu.unicauca.concesionaria.Service.InitialSetupService;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public class InitialSetupView {

    private final VBox root = new VBox();

    public InitialSetupView(
            InitialSetupService setupService,
            Runnable onSetupComplete) {

        Label title = new Label("KIA Concesionaria");
        title.getStyleClass().add("login-title");

        Label subtitle = new Label(
                "Configuración inicial del gerente");
        subtitle.getStyleClass().add("login-subtitle");

        clsEmployee activeManager = setupService.opGetActiveManager();
        String managerInfo = activeManager != null
                ? "Empleado: " + activeManager.getAttName()
                        + " (ID " + activeManager.getAttEmployeeId() + ")"
                : "Gerente activo requerido";

        Label employee = new Label(managerInfo);
        employee.getStyleClass().add("login-subtitle");

        TextField txtUsername = new TextField();
        txtUsername.setPromptText("Nombre de usuario");

        PasswordField txtPassword = new PasswordField();
        txtPassword.setPromptText("Contraseña");

        PasswordField txtConfirm = new PasswordField();
        txtConfirm.setPromptText("Confirmar contraseña");

        txtUsername.getStyleClass().add("login-field");
        txtPassword.getStyleClass().add("login-field");
        txtConfirm.getStyleClass().add("login-field");

        Button btnCreate = new Button("Crear cuenta del gerente");
        btnCreate.getStyleClass().add("login-primary");
        btnCreate.setMaxWidth(Double.MAX_VALUE);
        btnCreate.setPrefHeight(42);
        btnCreate.setDefaultButton(true);

        Label lblMessage = new Label();
        lblMessage.getStyleClass().add("login-error");
        lblMessage.setWrapText(true);

        VBox card = new VBox(13,
                title,
                subtitle,
                employee,
                txtUsername,
                txtPassword,
                txtConfirm,
                btnCreate,
                lblMessage
        );

        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(28));
        card.setMaxWidth(390);
        card.getStyleClass().add("login-card");

        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(22));
        root.getStyleClass().add("login-root");
        root.getChildren().add(card);

        btnCreate.setOnAction(event -> {

            String username = txtUsername.getText().trim();
            String password = txtPassword.getText();
            String confirm = txtConfirm.getText();

            if (username.isEmpty() || password.isEmpty()) {
                lblMessage.setText("Complete todos los campos");
                return;
            }

            if (!password.equals(confirm)) {
                lblMessage.setText("Las contraseñas no coinciden");
                return;
            }

            try {
                setupService.opCreateFirstManager(
                        username, password);

                txtPassword.clear();
                txtConfirm.clear();

                Alert alert = new Alert(
                        Alert.AlertType.INFORMATION);

                alert.getDialogPane().getStylesheets().add(
                        getClass()
                                .getResource("/styles/dark-purple.css")
                                .toExternalForm()
                );

                alert.getDialogPane()
                        .getStyleClass().add("kia-dialog");

                alert.setGraphic(null);
                alert.setTitle("KIA Concesionaria");
                alert.setHeaderText("Cuenta creada correctamente");
                alert.setContentText(
                        "Ya puedes iniciar sesión como gerente.");

                alert.showAndWait();

                onSetupComplete.run();

            } catch (IllegalArgumentException |
                     IllegalStateException e) {

                lblMessage.setText(e.getMessage());

            } catch (Exception e) {

                lblMessage.setText(
                        "No se pudo completar la configuración");
            }
        });
    }

    public VBox getRoot() {
        return root;
    }
}
