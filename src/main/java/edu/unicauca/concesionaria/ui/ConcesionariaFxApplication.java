
package edu.unicauca.concesionaria.ui;

import edu.unicauca.concesionaria.ConcesionariaApplication;
import edu.unicauca.concesionaria.Controller.clsController;
import edu.unicauca.concesionaria.Model.clsEmployee;
import edu.unicauca.concesionaria.Service.AuthService;
import edu.unicauca.concesionaria.Service.MySalesGoalService;
import edu.unicauca.concesionaria.ui.util.UiKit;
import edu.unicauca.concesionaria.ui.view.LoginView;
import edu.unicauca.concesionaria.ui.view.MainView;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.stage.Stage;

import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import java.util.Objects;

import edu.unicauca.concesionaria.Service.UserRegistrationService;
import edu.unicauca.concesionaria.ui.view.RegisterView;
import edu.unicauca.concesionaria.Service.InitialSetupService;
import edu.unicauca.concesionaria.ui.view.InitialManagerEmployeeView;
import edu.unicauca.concesionaria.ui.view.InitialSetupView;
import javafx.scene.control.Alert;

public class ConcesionariaFxApplication extends Application {

    private ConfigurableApplicationContext springContext;

    public static void launch(String[] args) {
        Application.launch(ConcesionariaFxApplication.class, args);
    }

    @Override
    public void init() {
        springContext = new SpringApplicationBuilder(
                ConcesionariaApplication.class)
                .headless(false)
                .run();
    }

    // Primera ventana al ejecutar el programa
    @Override
        public void start(Stage stage) {

            InitialSetupService setupService =
                    springContext.getBean(InitialSetupService.class);

            if (setupService.opNeedsSetup()) {
                if (!setupService.opHasEmployees()) {
                    showInitialManagerSetup(stage,
                            "No hay empleados registrados en el sistema.\n" +
                            "Antes de registrar el primer usuario, debe ingresar los datos del o la gerente.");
                } else if (setupService.opGetActiveManager() == null
                        && !setupService.opManagerExists()) {
                    showInitialManagerSetup(stage,
                            "No hay un gerente registrado en el sistema.\n" +
                            "Antes de registrar el primer usuario, debe ingresar los datos del o la gerente.");
                } else {
                    showInitialSetup(stage);
                }
            } else {
                showLoginView(stage);
            }
        }

    private void showInitialManagerSetup(
            Stage stage,
            String notificationMessage) {

        InitialSetupService setupService =
                springContext.getBean(InitialSetupService.class);

        InitialManagerEmployeeView managerView =
                new InitialManagerEmployeeView(
                        setupService,
                        () -> showInitialSetup(stage)
                );

        Scene scene = new Scene(
                managerView.getRoot(), 520, 610
        );

        applyTheme(scene);

        stage.setMaximized(false);
        stage.setTitle("KIA - Registro inicial del gerente");

        stage.setMinWidth(460);
        stage.setMinHeight(560);

        stage.setScene(scene);

        stage.setWidth(520);
        stage.setHeight(610);

        stage.centerOnScreen();
        stage.show();

        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.initOwner(stage);

            var css = getClass().getResource("/styles/dark-purple.css");
            if (css != null) {
                alert.getDialogPane().getStylesheets().add(css.toExternalForm());
            }

            alert.getDialogPane().getStyleClass().add("kia-dialog");
            alert.setGraphic(null);
            alert.setTitle("KIA Concesionaria - Primer ingreso");
            alert.setHeaderText("Registro previo del gerente requerido");
            alert.setContentText(notificationMessage);
            alert.showAndWait();
        });
    }

    private void showInitialSetup(Stage stage) {

    InitialSetupService setupService =
            springContext.getBean(InitialSetupService.class);

    InitialSetupView setupView = new InitialSetupView(
            setupService,
            () -> showLoginView(stage)
    );

    Scene scene = new Scene(
            setupView.getRoot(), 500, 510
    );

    applyTheme(scene);

    stage.setMaximized(false);
    stage.setTitle("KIA - Configuración inicial");

    stage.setMinWidth(450);
    stage.setMinHeight(460);

    stage.setScene(scene);

    stage.setWidth(500);
    stage.setHeight(510);

    stage.centerOnScreen();
    stage.show();
}

    // Mostrar el inicio de sesión
    private void showLoginView(Stage stage) {

        AuthService authService =
                springContext.getBean(AuthService.class);

        LoginView loginView = new LoginView(
        authService,
        employee -> showMainView(stage, employee),
        () -> showRegisterView(stage)
);

        Scene scene = new Scene(
                loginView.getRoot(), 450, 400);

        UiKit.styleRoot(scene.getRoot());
        applyTheme(scene);

        stage.setMaximized(false);
        stage.setMinWidth(400);
        stage.setMinHeight(350);
        stage.setTitle("KIA - Inicio de sesión");
        stage.setScene(scene);

        stage.setWidth(450);
        stage.setHeight(400);
        stage.centerOnScreen();
        stage.show();
    }



private void showRegisterView(Stage stage) {

    UserRegistrationService registrationService =
            springContext.getBean(UserRegistrationService.class);

    RegisterView registerView = new RegisterView(
            registrationService,
            () -> showLoginView(stage)
    );

    Scene scene = new Scene(
            registerView.getRoot(), 500, 570
    );

    applyTheme(scene);

    stage.setMaximized(false);
    stage.setTitle("KIA - Registro de usuario");

    stage.setMinWidth(450);
    stage.setMinHeight(520);

    stage.setScene(scene);

    stage.setWidth(500);
    stage.setHeight(570);

    stage.centerOnScreen();
    stage.show();
}

    // Mostrar el sistema después de iniciar sesión
    private void showMainView(Stage stage,clsEmployee employee) {

        clsController controller =
                springContext.getBean(clsController.class);

        UserRegistrationService registrationService =
        springContext.getBean(UserRegistrationService.class);

        MySalesGoalService mySalesGoalService =
        springContext.getBean(MySalesGoalService.class);

        MainView mainView = new MainView(
        controller,
        employee,
        registrationService,
        mySalesGoalService,
        () -> {

            AuthService authService =
                    springContext.getBean(AuthService.class);

            authService.opClearSession();

            showLoginView(stage);
        }
);

        Scene scene = new Scene(
                mainView.getRoot(), 1100, 720);

        UiKit.styleRoot(scene.getRoot());
        applyTheme(scene);

        stage.setTitle("KIA Concesionaria");
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.setScene(scene);
        stage.setMaximized(true);
        stage.show();
    }

    private void applyTheme(Scene scene) {

        var css = Objects.requireNonNull(
                getClass().getResource("/styles/dark-purple.css"),
                "No se encontró dark-purple.css");

        scene.getStylesheets().add(css.toExternalForm());
    }

    @Override
    public void stop() {

        if (springContext != null) {
            springContext.close();
        }

        Platform.exit();
    }
}
