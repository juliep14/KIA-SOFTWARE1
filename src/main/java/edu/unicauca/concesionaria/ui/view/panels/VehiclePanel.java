package edu.unicauca.concesionaria.ui.view.panels;

import edu.unicauca.concesionaria.Controller.clsController;
import edu.unicauca.concesionaria.Model.EnumOptions;
import edu.unicauca.concesionaria.Model.enums.VehicleCategory;
import edu.unicauca.concesionaria.Model.enums.VehicleCondition;
import edu.unicauca.concesionaria.Model.enums.VehicleFuelType;
import edu.unicauca.concesionaria.Model.enums.VehicleStatus;
import edu.unicauca.concesionaria.Model.clsVehicle;
import edu.unicauca.concesionaria.ui.util.TableHelper;
import edu.unicauca.concesionaria.ui.util.UiKit;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TitledPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

public class VehiclePanel {

    private final clsController controller;
    private final TableView<clsVehicle> table = TableHelper.create();

    @SuppressWarnings("unchecked")
    public VehiclePanel(clsController controller) {
        this.controller = controller;

        // Columnas para la tabla de vehiculos
        table.getColumns().addAll(
                TableHelper.col("ID", v -> String.valueOf(v.getAttVehicleId())),
                TableHelper.col("Modelo", clsVehicle::getAttModel),
                TableHelper.col("Año", v -> String.valueOf(v.getAttYear())),
                TableHelper.col("Carrocería", clsVehicle::getAttBodyType),
                TableHelper.col("Combustible", v -> EnumOptions.opDisplay(VehicleFuelType.class, v.getAttFuelType())),
                TableHelper.col("Categoría", v -> EnumOptions.opDisplay(VehicleCategory.class, v.getAttCategory())),
                TableHelper.col("Placa", clsVehicle::getAttLicensePlate),
                TableHelper.col("Kilometraje", v -> String.valueOf(v.getAttMileage())),
                TableHelper.col("Condición", v -> EnumOptions.opDisplay(VehicleCondition.class, v.getAttCondition())),
                TableHelper.col("Color", v -> v.getAttColor() != null ? v.getAttColor() : ""),
                TableHelper.col("Estado", v -> EnumOptions.opDisplay(VehicleStatus.class, v.getAttStatus())));

        refreshTable();
    }

    public VBox getContent() {
        var id = UiKit.field("ID Unidad");
        var model = UiKit.field("Modelo (máx. 25)");
        var year = UiKit.field("Año");
        var bodyType = UiKit.field("Carrocería (ej. SUV, sedán)");
        var plate = UiKit.field("Placa (6 caracteres, única)");
        var mileage = UiKit.field("Kilometraje");
        var color = UiKit.field("Color (opcional)");

        ComboBox<VehicleFuelType> fuel = new ComboBox<>();
        UiKit.enumCombo(fuel, VehicleFuelType.class, VehicleFuelType.ELECTRIC);

        ComboBox<VehicleCategory> category = new ComboBox<>();
        UiKit.enumCombo(category, VehicleCategory.class, VehicleCategory.STANDARD);

        ComboBox<VehicleCondition> condition = new ComboBox<>();
        UiKit.enumCombo(condition, VehicleCondition.class, VehicleCondition.NEW);

        ComboBox<VehicleStatus> status = new ComboBox<>();
        UiKit.enumCombo(status, VehicleStatus.class, VehicleStatus.AVAILABLE);

        Runnable clearForm = () -> {
            id.clear();
            model.clear();
            year.clear();
            bodyType.clear();
            plate.clear();
            mileage.clear();
            color.clear();
            fuel.setValue(VehicleFuelType.ELECTRIC);
            category.setValue(VehicleCategory.STANDARD);
            condition.setValue(VehicleCondition.NEW);
            status.setValue(VehicleStatus.AVAILABLE);
        };

        // Botón: Limpiar
        var clearBtn = UiKit.secondaryButton("Limpiar");
        clearBtn.setOnAction(e -> clearForm.run());

        GridPane form = UiKit.formGrid(2);
        UiKit.addFormRow(form, 0, "ID Unidad", id);
        UiKit.addFormRow(form, 1, "Modelo", model);
        UiKit.addFormRow(form, 2, "Año", year);
        UiKit.addFormRow(form, 3, "Carrocería", bodyType);
        UiKit.addFormRow(form, 4, "Combustible", fuel);
        UiKit.addFormRow(form, 5, "Categoría", category);
        UiKit.addFormRow(form, 6, "Placa", plate);
        UiKit.addFormRow(form, 7, "Kilometraje", mileage);
        UiKit.addFormRow(form, 8, "Condición", condition);
        UiKit.addFormRow(form, 9, "Color", color);
        UiKit.addFormRow(form, 10, "Estado", status);

        GridPane.setColumnSpan(clearBtn, 2);
        form.add(clearBtn, 0, 11);

        // Botón: Registrar Unidad 
        var registerBtn = UiKit.primaryButton("Registrar Unidad");
        registerBtn.setOnAction(e -> UiKit.run(() -> {
            controller.opRegisterVehicle(
                    UiKit.parseInt(id.getText(), "ID Unidad"),
                    UiKit.emptyToNull(model.getText()),
                    UiKit.parseInt(year.getText(), "Año"),
                    UiKit.emptyToNull(bodyType.getText()),
                    EnumOptions.opValue(fuel.getValue()),
                    EnumOptions.opValue(category.getValue()),
                    UiKit.emptyToNull(plate.getText()),
                    UiKit.parseDouble(mileage.getText(), "Kilometraje"),
                    EnumOptions.opValue(condition.getValue()),
                    UiKit.emptyToNull(color.getText()),
                    EnumOptions.opValue(status.getValue()));
            clearForm.run();
            refreshTable();
        }));

        // Botón: Actualizar Unidad 
        var updateBtn = UiKit.primaryButton("Actualizar Unidad");
        updateBtn.setOnAction(e -> UiKit.run(() -> {
            controller.opUpdateVehicle(
                    UiKit.parseInt(id.getText(), "ID Unidad"),                     
                    UiKit.parseInt(year.getText(), "Año"),
                    UiKit.emptyToNull(model.getText()),
                    UiKit.emptyToNull(bodyType.getText()),
                    UiKit.emptyToNull(plate.getText()),
                    UiKit.parseDouble(mileage.getText(), "Kilometraje"),
                    UiKit.emptyToNull(color.getText()),
                    EnumOptions.opValue(status.getValue()));
            clearForm.run();
            refreshTable();
        }));

        // Listener en la tabla: carga la unidad en el formulario para editarla
        table.setRowFactory(tv -> {
            TableRow<clsVehicle> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (!row.isEmpty()) {
                    clsVehicle vehicle = row.getItem();
                    if (vehicle != null) {
                        id.setText(String.valueOf(vehicle.getAttVehicleId()));
                        model.setText(vehicle.getAttModel() != null ? vehicle.getAttModel() : "");
                        year.setText(vehicle.getAttYear() != null ? String.valueOf(vehicle.getAttYear()) : "");
                        bodyType.setText(vehicle.getAttBodyType() != null ? vehicle.getAttBodyType() : "");
                        fuel.setValue(EnumOptions.opFromValue(VehicleFuelType.class, vehicle.getAttFuelType()));
                        category.setValue(EnumOptions.opFromValue(VehicleCategory.class, vehicle.getAttCategory()));
                        plate.setText(vehicle.getAttLicensePlate() != null ? vehicle.getAttLicensePlate() : "");
                        mileage.setText(String.valueOf(vehicle.getAttMileage()));
                        condition.setValue(EnumOptions.opFromValue(VehicleCondition.class, vehicle.getAttCondition()));
                        color.setText(vehicle.getAttColor() != null ? vehicle.getAttColor() : "");
                        status.setValue(EnumOptions.opFromValue(VehicleStatus.class, vehicle.getAttStatus()));
                    }
                }
            });
            return row;
        });

        TitledPane formSection = UiKit.section("Formulario de Unidad", form);
        formSection.setExpanded(true);

        VBox box = UiKit.panelVBox(
                UiKit.title("Gestión de Unidades"),
                UiKit.muted("Registro de unidades para el inventario y modificación de sus datos (placa, color, combustible, estado, etc.)."),
                formSection,
                UiKit.buttonRow(registerBtn, updateBtn),
                table);

        table.setPrefHeight(300);
        return box;
    }

    private void refreshTable() {
        TableHelper.setItems(table, controller.opGetAllVehicles());
    }
}
