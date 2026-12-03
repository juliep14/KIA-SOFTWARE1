
package edu.unicauca.concesionaria.ui.view;

import edu.unicauca.concesionaria.Controller.clsController;
import edu.unicauca.concesionaria.Model.clsEmployee;
import edu.unicauca.concesionaria.Model.EmployeePermission;
import edu.unicauca.concesionaria.ui.Theme;
import edu.unicauca.concesionaria.ui.util.UiKit;

import edu.unicauca.concesionaria.ui.view.panels.CustomerPanel;
import edu.unicauca.concesionaria.ui.view.panels.EmployeePanel;
import edu.unicauca.concesionaria.ui.view.panels.VehiclePanel;
import edu.unicauca.concesionaria.ui.view.panels.SalesGoalPanel;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import edu.unicauca.concesionaria.Service.UserRegistrationService;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.Alert;
import javafx.scene.control.TextArea;
import javafx.scene.control.Dialog;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ButtonBar;

import edu.unicauca.concesionaria.Service.MySalesGoalService;
import edu.unicauca.concesionaria.ui.view.panels.MySalesGoalPanel;



public class MainView {


    private void styleDialog(Dialog<?> dialog) {

    dialog.getDialogPane()
            .getStylesheets()
            .add(getClass()
                    .getResource("/styles/dark-purple.css")
                    .toExternalForm());

    dialog.getDialogPane()
            .getStyleClass()
            .add("kia-dialog");
    } 

    private final BorderPane root = new BorderPane();

        public MainView(clsController controller,
                    clsEmployee employee,
                    UserRegistrationService registrationService,
                    MySalesGoalService mySalesGoalService,
                    Runnable onLogout) {

        // Encabezado con nombre y rol
        Label header = new Label(
                "KIA Concesionaria | " +
                employee.getAttName() + " | " +
                employee.opGetRoleDisplayName()
        );

        header.setStyle(
                "-fx-text-fill: " + Theme.TEXT +
                "; -fx-font-size: 16px; -fx-font-weight: bold;"
        );



        // Botón de cerrar sesión
        Button btnLogout = new Button("Cerrar sesión");
        btnLogout.getStyleClass().add("kia-logout");

        btnLogout.setOnAction(event -> onLogout.run());

        Button btnAuthorize = new Button("Autorizar usuario");

        btnAuthorize.getStyleClass().add("login-primary");

        btnAuthorize.setOnAction(event -> {
            opShowInvitationDialog(registrationService);
        });
    
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

       HBox topBar = new HBox(
        16, header, spacer
        );

        if (employee.opIsManager()) {
            topBar.getChildren().add(btnAuthorize);
        }

        topBar.getChildren().add(btnLogout);

        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(12, 16, 12, 16));
        topBar.setStyle(
                "-fx-background-color: " + Theme.BG_PANEL + ";"
        );

        // Pestañas de la aplicación
        TabPane tabs = new TabPane();

        tabs.setTabClosingPolicy(
                TabPane.TabClosingPolicy.UNAVAILABLE
        );

        tabs.setStyle(
                "-fx-background-color: " + Theme.BG_DARK + ";"
        );

        // Gestión de empleados
        if (employee.opHasPermission(
                EmployeePermission.MANAGE_EMPLOYEES)) {

            tabs.getTabs().add(createTab(
                    "Empleados",
                    new EmployeePanel(controller).getContent()
            ));
        }

        // Gestión de clientes
        if (employee.opHasPermission(
                EmployeePermission.MANAGE_CUSTOMERS)) {

            tabs.getTabs().add(createTab(
                    "Clientes",
                    new CustomerPanel(controller).getContent()
            ));
        }

        // Gestión de inventario
        if (employee.opHasPermission(
                EmployeePermission.MANAGE_INVENTORY)) {

            tabs.getTabs().add(createTab(
                    "Unidades",
                    new VehiclePanel(controller).getContent()
            ));
        }

        // Consulta y gestión de metas
        if (employee.opHasPermission(
                EmployeePermission.MANAGE_SALES_GOALS)) {

            tabs.getTabs().add(createTab(
                    "Metas",
                    new SalesGoalPanel(controller).getContent()
            ));
        }
        // El vendedor consulta exclusivamente sus metas
        if (employee.opIsSeller()) {

        tabs.getTabs().add(createTab(
                 "Mis metas",
                 new MySalesGoalPanel(
                    mySalesGoalService).getContent()
    ));
}
        root.setTop(topBar);
        root.setCenter(tabs);

        UiKit.styleRoot(root);
    }
    
        private void opShowInvitationDialog(
                UserRegistrationService registrationService) {

            TextInputDialog dialog = new TextInputDialog();

            styleDialog(dialog);
            dialog.setGraphic(null);

            dialog.setTitle("KIA - Autorizar usuario");
            dialog.setHeaderText("Autorizar registro de vendedor");
            dialog.setContentText("ID del empleado:");

            dialog.showAndWait().ifPresent(input -> {

                try {
                    int employeeId = Integer.parseInt(input.trim());

                    String invitationCode =
                            registrationService.opGenerateInvitation(employeeId);

                    Dialog<Void> resultDialog = new Dialog<>();
                    styleDialog(resultDialog);
                    resultDialog.setGraphic(null);
                    resultDialog.setTitle("KIA - Invitación creada");
                    resultDialog.setHeaderText(
                            "Invitación generada correctamente");

                    TextArea codeArea = new TextArea(invitationCode);

                    codeArea.setEditable(false);
                    codeArea.setWrapText(true);
                    codeArea.setPrefRowCount(3);
                    codeArea.setPrefColumnCount(35);

                    ButtonType closeButton =
                            new ButtonType("Cerrar",
                                    ButtonBar.ButtonData.CANCEL_CLOSE);

                    resultDialog.getDialogPane()
                            .getButtonTypes().add(closeButton);

                    resultDialog.getDialogPane()
                            .setContent(codeArea);

                    resultDialog.showAndWait();

                } catch (NumberFormatException e) {

                    Alert alert = new Alert(Alert.AlertType.ERROR);
                    styleDialog(alert);
                    alert.setGraphic(null);
                    alert.setTitle("KIA");
                    alert.setHeaderText("Identificación incorrecta");
                    alert.setContentText(
                            "Ingrese un ID de empleado válido");
                    alert.showAndWait();

                } catch (Exception e) {

                    Alert alert = new Alert(Alert.AlertType.ERROR);
                    styleDialog(alert);
                    alert.setGraphic(null);
                    alert.setTitle("KIA");
                    alert.setHeaderText("No se pudo generar la invitación");
                    alert.setContentText(e.getMessage());
                    alert.showAndWait();
                }
            });
        }

    private Tab createTab(String title, javafx.scene.Node content) {

        Tab tab = new Tab(title, UiKit.scrollable(content));

        tab.setStyle(
                "-fx-background-color: " + Theme.BG_DARK + ";"
        );

        return tab;
    }

    public BorderPane getRoot() {
        return root;
    }
}
