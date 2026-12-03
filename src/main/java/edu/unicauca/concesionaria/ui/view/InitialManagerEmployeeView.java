package edu.unicauca.concesionaria.ui.view;

import edu.unicauca.concesionaria.Service.InitialSetupService;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.sql.Date;
import java.time.LocalDate;

public class InitialManagerEmployeeView {

    private final VBox root = new VBox();

    public InitialManagerEmployeeView(
            InitialSetupService setupService,
            Runnable onManagerRegistered) {

        Label title = new Label("KIA Concesionaria");
        title.getStyleClass().add("login-title");

        Label subtitle = new Label(
                "Registro inicial del o la gerente");
        subtitle.getStyleClass().add("login-subtitle");

        Label roleInfo = new Label(
                "Rol asignado: Gerente | Estado: Activo");
        roleInfo.getStyleClass().add("login-subtitle");

        TextField txtEmployeeId = new TextField();
        txtEmployeeId.setPromptText("ID del gerente (número entero)");

        TextField txtName = new TextField();
        txtName.setPromptText("Nombre completo (3-50 caracteres)");

        TextField txtPhone = new TextField();
        txtPhone.setPromptText("Teléfono (10 dígitos)");

        TextField txtSalary = new TextField();
        txtSalary.setPromptText("Salario");

        DatePicker dpHireDate = new DatePicker(LocalDate.now());
        dpHireDate.setPromptText("Fecha de contratación");
        dpHireDate.setMaxWidth(Double.MAX_VALUE);
        dpHireDate.setStyle(
                "-fx-background-color: #29283a; " +
                "-fx-border-color: #59516c; " +
                "-fx-border-radius: 7; " +
                "-fx-background-radius: 7;"
        );
        dpHireDate.getEditor().setStyle(
                "-fx-background-color: #29283a; " +
                "-fx-text-fill: #ffffff; " +
                "-fx-prompt-text-fill: #aaa3bc; " +
                "-fx-padding: 10 12; " +
                "-fx-font-size: 13px;"
        );

        txtEmployeeId.getStyleClass().add("login-field");
        txtName.getStyleClass().add("login-field");
        txtPhone.getStyleClass().add("login-field");
        txtSalary.getStyleClass().add("login-field");

        Button btnRegister = new Button("Registrar gerente y continuar");
        btnRegister.getStyleClass().add("login-primary");
        btnRegister.setMaxWidth(Double.MAX_VALUE);
        btnRegister.setPrefHeight(42);
        btnRegister.setDefaultButton(true);

        Label lblMessage = new Label();
        lblMessage.getStyleClass().add("login-error");
        lblMessage.setWrapText(true);

        VBox card = new VBox(12,
                title,
                subtitle,
                roleInfo,
                txtEmployeeId,
                txtName,
                txtPhone,
                txtSalary,
                dpHireDate,
                btnRegister,
                lblMessage
        );

        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(28));
        card.setMaxWidth(410);
        card.getStyleClass().add("login-card");

        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(22));
        root.getStyleClass().add("login-root");
        root.getChildren().add(card);

        btnRegister.setOnAction(event -> {

            String idText = txtEmployeeId.getText().trim();
            String name = txtName.getText().trim();
            String phone = txtPhone.getText().trim();
            String salaryText = txtSalary.getText().trim();
            LocalDate hireLocalDate = dpHireDate.getValue();

            if (idText.isEmpty() || name.isEmpty()
                    || phone.isEmpty() || salaryText.isEmpty()
                    || hireLocalDate == null) {
                lblMessage.setText("Complete todos los campos del gerente");
                return;
            }

            int employeeId;
            try {
                employeeId = Integer.parseInt(idText);
            } catch (NumberFormatException e) {
                lblMessage.setText("El ID del gerente debe ser un número entero válido");
                return;
            }

            double salary;
            try {
                salary = Double.parseDouble(salaryText);
            } catch (NumberFormatException e) {
                lblMessage.setText("El salario debe ser un número válido");
                return;
            }

            try {
                setupService.opRegisterFirstManagerEmployee(
                        employeeId,
                        name,
                        phone,
                        salary,
                        Date.valueOf(hireLocalDate)
                );

                lblMessage.setText("");

                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.initOwner(root.getScene() != null ? root.getScene().getWindow() : null);

                alert.getDialogPane().getStylesheets().add(
                        getClass()
                                .getResource("/styles/dark-purple.css")
                                .toExternalForm()
                );

                alert.getDialogPane().getStyleClass().add("kia-dialog");
                alert.setGraphic(null);
                alert.setTitle("KIA Concesionaria");
                alert.setHeaderText("Gerente registrado correctamente");
                alert.setContentText(
                        "El gerente fue registrado en la tabla de empleados. " +
                        "Ahora cree su usuario y contraseña para el primer ingreso.");

                alert.showAndWait();

                onManagerRegistered.run();

            } catch (RuntimeException e) {
                String msg = e.getMessage();
                lblMessage.setText(msg != null && !msg.isBlank()
                        ? msg
                        : "No se pudo registrar el gerente");
            }
        });
    }

    public VBox getRoot() {
        return root;
    }
}
