package edu.unicauca.concesionaria.ui.view.panels;

import edu.unicauca.concesionaria.Controller.clsController;
import edu.unicauca.concesionaria.Model.EnumOptions;
import edu.unicauca.concesionaria.Model.clsSalesGoal;
import edu.unicauca.concesionaria.Model.enums.SalesGoalState;
import edu.unicauca.concesionaria.Model.enums.SalesGoalType;
import edu.unicauca.concesionaria.ui.util.TableHelper;
import edu.unicauca.concesionaria.ui.util.UiKit;

import javafx.scene.control.ComboBox;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TitledPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

import java.time.LocalDate;

public class SalesGoalPanel {

    private final clsController controller;
    private final TableView<clsSalesGoal> goalTable = TableHelper.create();

    @SuppressWarnings("unchecked")
    public SalesGoalPanel(clsController controller) {
        this.controller = controller;

        // Columnas para tabla de metas con porcentaje de cumplimiento y monto vendido
        goalTable.getColumns().addAll(
                TableHelper.col("ID Meta", g -> String.valueOf(g.getAttSalesGoalId())),
                TableHelper.col("ID Vendedor", g -> g.getAttEmployee() != null ? String.valueOf(g.getAttEmployee().getAttEmployeeId()) : ""),
                TableHelper.col("Vendedor", g -> g.getAttEmployee() != null && g.getAttEmployee().getAttName() != null ? g.getAttEmployee().getAttName() : ""),
                TableHelper.col("Tipo", g -> EnumOptions.opDisplay(SalesGoalType.class, g.getAttGoalType())),
                TableHelper.col("Meta ($)", g -> String.format("%,.2f", g.getAttTargetValue())),
                TableHelper.col("Total Vendido ($)", g -> String.format("%,.2f", g.getAttAchievedValue())),
                TableHelper.col("% Cumplimiento", g -> String.format("%.2f%%", g.getAttCompliancePercentage())),
                TableHelper.col("Fecha Inicio", g -> g.getAttStartDate() != null ? String.valueOf(g.getAttStartDate()) : ""),
                TableHelper.col("Fecha Fin", g -> g.getAttEndDate() != null ? String.valueOf(g.getAttEndDate()) : ""),
                TableHelper.col("Estado", g -> EnumOptions.opDisplay(SalesGoalState.class, g.getAttState()))
        );

        // Cargar datos iniciales
        refreshGoalTable();
    }

    public VBox getContent() {

        // region FORMULARIO META DE VENTAS

        var goalId = UiKit.field("ID meta");
        var goalEmpId = UiKit.field("ID vendedor");

        ComboBox<SalesGoalType> goalType = new ComboBox<>();
        UiKit.enumCombo(goalType, SalesGoalType.class, SalesGoalType.MONTHLY);

        var goalTarget = UiKit.field("Valor objetivo ($)");

        var goalStartDate = UiKit.datePicker("Fecha inicio");
        goalStartDate.setValue(LocalDate.now());

        ComboBox<SalesGoalState> goalState = new ComboBox<>();
        UiKit.enumCombo(goalState, SalesGoalState.class, SalesGoalState.ACTIVE);

        Runnable clearGoalForm = () -> {
            goalId.clear();
            goalEmpId.clear();
            goalType.setValue(SalesGoalType.MONTHLY);
            goalTarget.clear();
            goalStartDate.setValue(LocalDate.now());
            goalState.setValue(SalesGoalState.ACTIVE);
        };

        // Botón: Limpiar
        var clearGoalBtn = UiKit.secondaryButton("Limpiar");
        clearGoalBtn.setOnAction(e -> {
            clearGoalForm.run();
            UiKit.run(this::refreshGoalTable);
        });

        GridPane goalFormGrid = UiKit.formGrid(2);

        UiKit.addFormRow(goalFormGrid, 0, "ID meta", goalId);
        UiKit.addFormRow(goalFormGrid, 1, "ID vendedor", goalEmpId);
        UiKit.addFormRow(goalFormGrid, 2, "Tipo de meta", goalType);
        UiKit.addFormRow(goalFormGrid, 3, "Valor objetivo ($)", goalTarget);
        UiKit.addFormRow(goalFormGrid, 4, "Fecha inicio", goalStartDate);
        UiKit.addFormRow(goalFormGrid, 5, "Estado", goalState);

        GridPane.setColumnSpan(clearGoalBtn, 2);
        goalFormGrid.add(clearGoalBtn, 0, 6);

        // Botón: Asignar Meta
        var registerGoalBtn = UiKit.primaryButton("Asignar Meta");

        registerGoalBtn.setOnAction(e -> UiKit.run(() -> {
            controller.opRegisterSalesGoal(
                    UiKit.parseInt(goalId.getText(), "ID meta"),
                    UiKit.parseInt(goalEmpId.getText(), "ID vendedor"),
                    EnumOptions.opValue(goalType.getValue()),
                    UiKit.parseDouble(goalTarget.getText(), "Valor objetivo"),
                    UiKit.toSqlDate(goalStartDate),
                    EnumOptions.opValue(goalState.getValue())
            );

            refreshGoalTable();
            clearGoalForm.run();
        }));

        // Botón: Actualizar Meta
        var updateGoalBtn = UiKit.primaryButton("Actualizar Meta");

        updateGoalBtn.setOnAction(e -> UiKit.run(() -> {
            controller.opUpdateSalesGoal(
                    UiKit.parseInt(goalId.getText(), "ID meta"),
                    UiKit.parseDouble(goalTarget.getText(), "Valor objetivo"),
                    EnumOptions.opValue(goalType.getValue()),
                    UiKit.toSqlDate(goalStartDate),
                    EnumOptions.opValue(goalState.getValue())
            );

            refreshGoalTable();
            clearGoalForm.run();
        }));

        // Botón: Consultar metas del vendedor
        var consultEmployeeGoalsBtn = UiKit.primaryButton("Consultar metas del vendedor");
        consultEmployeeGoalsBtn.setOnAction(e -> UiKit.run(() -> {
            int employeeId = UiKit.parseInt(goalEmpId.getText(), "ID vendedor");

            TableHelper.setItems(
                    goalTable,
                    controller.opGetSalesGoalsByEmployee(employeeId)
            );
        }));

        // endregion

        // Listener de selección en tabla de metas:
        // Carga los datos de la meta seleccionada en el formulario.
        goalTable.setRowFactory(tv -> {
            TableRow<clsSalesGoal> row = new TableRow<>();

            row.setOnMouseClicked(event -> {
                if (!row.isEmpty()) {
                    clsSalesGoal g = row.getItem();

                    if (g != null) {
                        goalId.setText(String.valueOf(g.getAttSalesGoalId()));

                        if (g.getAttEmployee() != null) {
                            goalEmpId.setText(String.valueOf(g.getAttEmployee().getAttEmployeeId()));
                        }

                        if (g.getAttGoalType() != null) {
                            goalType.setValue(EnumOptions.opFromValue(SalesGoalType.class, g.getAttGoalType()));
                        }

                        goalTarget.setText(String.valueOf(g.getAttTargetValue()));

                        goalStartDate.setValue(UiKit.toLocalDate(g.getAttStartDate()));

                        if (g.getAttState() != null) {
                            goalState.setValue(EnumOptions.opFromValue(SalesGoalState.class, g.getAttState()));
                        }
                    }
                }
            });

            return row;
        });

        TitledPane goalFormSection = UiKit.section("Configurar Meta Comercial", goalFormGrid);
        goalFormSection.setExpanded(true);

        goalTable.setPrefHeight(350);

        VBox box = UiKit.panelVBox(
                UiKit.title("Metas Comerciales y Cumplimiento"),
                UiKit.muted("Asigne o modifique metas individuales de vendedores y consulte su porcentaje de cumplimiento alcanzado."),
                goalFormSection,
                UiKit.buttonRow(
                        registerGoalBtn,
                        updateGoalBtn,
                        consultEmployeeGoalsBtn
                ),
                goalTable
        );

        return box;
    }

    private void refreshGoalTable() {
        TableHelper.setItems(goalTable, controller.opGetAllSalesGoals());
    }
}
