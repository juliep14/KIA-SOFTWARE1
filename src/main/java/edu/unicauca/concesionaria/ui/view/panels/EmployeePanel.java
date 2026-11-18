package edu.unicauca.concesionaria.ui.view.panels;

import edu.unicauca.concesionaria.Controller.clsController;
import edu.unicauca.concesionaria.Model.EmployeePermission;
import edu.unicauca.concesionaria.Model.enums.EmployeeRole;
import edu.unicauca.concesionaria.Model.EnumOptions;
import edu.unicauca.concesionaria.Model.enums.PersonState;
import edu.unicauca.concesionaria.Model.enums.SalesGoalState;
import edu.unicauca.concesionaria.Model.enums.SalesGoalType;
import edu.unicauca.concesionaria.Model.clsEmployee;
import edu.unicauca.concesionaria.Model.clsSalesGoal;
import edu.unicauca.concesionaria.ui.util.TableHelper;
import edu.unicauca.concesionaria.ui.util.UiKit;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Separator;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TitledPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.util.Collection;
import java.util.stream.Collectors;

public class EmployeePanel {

    private final clsController controller;
    private final TableView<clsEmployee> table = TableHelper.create();
    private final TableView<clsSalesGoal> goalTable = TableHelper.create();

    @SuppressWarnings("unchecked")
    public EmployeePanel(clsController controller) {
        this.controller = controller;

        // Columnas para tabla de empleados
        table.getColumns().addAll(
                TableHelper.col("ID Vendedor", e -> String.valueOf(e.getAttEmployeeId())),
                TableHelper.col("Nombre", clsEmployee::getAttName),
                TableHelper.col("Teléfono", clsEmployee::getAttPhone),
                TableHelper.col("Salario", e -> String.valueOf(e.getAttSalary())),
                TableHelper.col("Contratación", e -> e.getAttHireDate() == null ? "" : String.valueOf(e.getAttHireDate())),
                TableHelper.col("Rol", clsEmployee::opGetRoleDisplayName),
                TableHelper.col("Estado", e -> EnumOptions.opDisplay(PersonState.class, e.getAttState())));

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
                TableHelper.col("Estado", g -> EnumOptions.opDisplay(SalesGoalState.class, g.getAttState())));

        // Cargar datos iniciales
        refreshTable();
        refreshGoalTable();
    }

    public VBox getContent() {
        // region FORMULARIO EMPLEADO
        var id = UiKit.field("ID empleado");
        var name = UiKit.field("Nombre (máx. 50)");
        var phone = UiKit.field("Teléfono (10 dígitos, único)");
        var salary = UiKit.field("Salario (NUMBER(8))");
        ComboBox<EmployeeRole> role = new ComboBox<>();
        UiKit.enumCombo(role, EmployeeRole.class, EmployeeRole.SELLER);
        var rolePermissions = UiKit.muted("");
        role.valueProperty().addListener((obs, oldValue, newValue) -> {
            if (newValue != null) {
                rolePermissions.setText("Permisos: " + opPermissionSummary(
                        controller.opGetPermissionsByRole(EnumOptions.opValue(newValue))));
            } else {
                rolePermissions.setText("");
            }
        });
        rolePermissions.setText("Permisos: " + opPermissionSummary(
                controller.opGetPermissionsByRole(EnumOptions.opValue(role.getValue()))));
        ComboBox<PersonState> state = new ComboBox<>();
        UiKit.enumCombo(state, PersonState.class, PersonState.ACTIVE);
        var hireDate = UiKit.datePicker("Fecha contratación");

        Runnable clearForm = () -> {
            id.clear();
            name.clear();
            phone.clear();
            salary.clear();
            role.setValue(EmployeeRole.SELLER);
            state.setValue(PersonState.ACTIVE);
            hireDate.setValue(null);
        };

        // Botón: Limpiar
        var clearBtn = UiKit.secondaryButton("Limpiar");
        clearBtn.setOnAction(e -> clearForm.run());

        GridPane form = UiKit.formGrid(2);
        UiKit.addFormRow(form, 0, "ID empleado", id);
        UiKit.addFormRow(form, 1, "Nombre", name);
        UiKit.addFormRow(form, 2, "Teléfono", phone);
        UiKit.addFormRow(form, 3, "Salario", salary);
        UiKit.addFormRow(form, 4, "Rol", role);
        UiKit.addFormRow(form, 5, "Estado", state);
        UiKit.addFormRow(form, 6, "Contratación", hireDate);
        UiKit.addFormRow(form, 7, "Permisos del rol", rolePermissions);

        GridPane.setColumnSpan(clearBtn, 2);
        form.add(clearBtn, 0, 8);

        // Botón: Registrar Empleado
        var registerBtn = UiKit.primaryButton("Registrar Empleado");
        registerBtn.setOnAction(e -> UiKit.run(() -> {
            controller.opRegisterEmployee(
                    UiKit.parseInt(id.getText(), "ID"),
                    UiKit.requireNonBlank(name.getText(), "Nombre"),
                    UiKit.requireNonBlank(phone.getText(), "Teléfono"),
                    UiKit.parseDouble(salary.getText(), "Salario"),
                    UiKit.toSqlDate(hireDate),
                    EnumOptions.opValue(role.getValue()),
                    EnumOptions.opValue(state.getValue()));
            clearForm.run();
            refreshTable();
        }));

        // Botón: Actualizar Empleado 
        var updateBtn = UiKit.primaryButton("Actualizar Empleado");
        updateBtn.setOnAction(e -> UiKit.run(() -> {
            controller.opUpdateEmployee(
                    UiKit.parseInt(id.getText(), "ID"),
                    UiKit.emptyToNull(name.getText()),
                    UiKit.emptyToNull(phone.getText()),
                    UiKit.parseDouble(salary.getText(), "Salario"),
                    EnumOptions.opValue(state.getValue()));
            clearForm.run();
            refreshTable();
        }));

        // Botón: Buscar Empleado
        var searchBtn = UiKit.primaryButton("Buscar Empleado");
        searchBtn.setOnAction(e -> UiKit.run(() -> {
            int idVal = UiKit.parseInt(id.getText(), "ID");
            clsEmployee varEmployee = controller.opGetEmployeeById(idVal);
            if (varEmployee != null) {
                UiKit.showInfo("Información del Empleado", String.format(
                        "ID del vendedor: %d\n"
                        + "Nombre: %s\n"
                        + "Teléfono: %s\n"
                        + "Salario: $%,.2f\n"
                        + "Rol: %s\n"
                        + "Permisos: %s\n"
                        + "Fecha de contratación: %s\n",
                        idVal,
                        varEmployee.getAttName(),
                        varEmployee.getAttPhone(),
                        varEmployee.getAttSalary(),
                        varEmployee.opGetRoleDisplayName(),
                        varEmployee.opGetPermissionsSummary(),
                        (varEmployee.getAttHireDate() != null)
                        ? varEmployee.getAttHireDate().toString()
                        : "Error al obtener fecha"));
            }
            clearForm.run();
        }));
        // endregion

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
        clearGoalBtn.setOnAction(e -> clearGoalForm.run());

        GridPane goalFormGrid = UiKit.formGrid(2);
        UiKit.addFormRow(goalFormGrid, 0, "ID meta", goalId);
        UiKit.addFormRow(goalFormGrid, 1, "ID vendedor", goalEmpId);
        UiKit.addFormRow(goalFormGrid, 2, "Tipo de meta", goalType);
        UiKit.addFormRow(goalFormGrid, 3, "Valor objetivo ($)", goalTarget);
        UiKit.addFormRow(goalFormGrid, 4, "Fecha inicio", goalStartDate);
        UiKit.addFormRow(goalFormGrid, 5, "Estado", goalState);

        GridPane.setColumnSpan(clearGoalBtn, 2);
        goalFormGrid.add(clearGoalBtn, 0, 5);

        // Botón: Asignar Meta
        var registerGoalBtn = UiKit.primaryButton("Asignar Meta");
        registerGoalBtn.setOnAction(e -> UiKit.run(() -> {
            controller.opRegisterSalesGoal(
                    UiKit.parseInt(goalId.getText(), "ID meta"),
                    UiKit.parseInt(goalEmpId.getText(), "ID vendedor"),
                    EnumOptions.opValue(goalType.getValue()),
                    UiKit.parseDouble(goalTarget.getText(), "Valor objetivo"),
                    UiKit.toSqlDate(goalStartDate),
                    EnumOptions.opValue(goalState.getValue()));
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
                    EnumOptions.opValue(goalState.getValue()));
            refreshGoalTable();
            clearGoalForm.run();
        }));
        // endregion

        // Listener de selección en tabla de empleados:
        // Carga los datos del empleado seleccionado en su formulario.
        table.setRowFactory(tv -> {
            TableRow<clsEmployee> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (!row.isEmpty()) {
                    clsEmployee emp = row.getItem();
                    if (emp != null) {
                        // Llenar formulario de empleado
                        id.setText(String.valueOf(emp.getAttEmployeeId()));
                        name.setText(emp.getAttName() != null ? emp.getAttName() : "");
                        phone.setText(emp.getAttPhone() != null ? emp.getAttPhone() : "");
                        salary.setText(String.valueOf(emp.getAttSalary()));
                        role.setValue(EnumOptions.opFromValue(EmployeeRole.class, emp.getAttRole()));
                        rolePermissions.setText("Permisos: " + opPermissionSummary(emp.opGetPermissions()));
                        state.setValue(EnumOptions.opFromValue(PersonState.class, emp.getAttState()));

                        hireDate.setValue(UiKit.toLocalDate(emp.getAttHireDate()));

                        // Vincular automáticamente el vendedor seleccionado al formulario de metas.
                        goalEmpId.setText(String.valueOf(emp.getAttEmployeeId()));
                    }
                }
            });
            return row;
        });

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

        TitledPane empFormSection = UiKit.section("Formulario de Empleado", form);
        empFormSection.setExpanded(true);

        TitledPane goalFormSection = UiKit.section("Configurar Meta Comercial", goalFormGrid);
        goalFormSection.setExpanded(true);

        table.setPrefHeight(230);
        goalTable.setPrefHeight(230);

        VBox box = UiKit.panelVBox(
                UiKit.title("Gestión de Empleados"),
                UiKit.muted("Roles Gerente/Vendedor (un solo gerente). Teléfono único."),
                empFormSection,
                UiKit.buttonRow(registerBtn, updateBtn, searchBtn),
                table,
                new Separator(),
                UiKit.title("Metas Comerciales y Cumplimiento"),
                UiKit.muted("Asigne o modifique metas individuales de vendedores y consulte su porcentaje de cumplimiento alcanzado."),
                goalFormSection,
                UiKit.buttonRow(registerGoalBtn, updateGoalBtn),
                goalTable);

        return box;
    }

    private static String opPermissionSummary(Collection<EmployeePermission> prmPermissions) {
        if (prmPermissions == null || prmPermissions.isEmpty()) {
            return "Sin permisos";
        }
        return prmPermissions.stream()
                .map(EmployeePermission::getAttDescription)
                .sorted()
                .collect(Collectors.joining(", "));
    }

    private void refreshTable() {
        TableHelper.setItems(table, controller.opGetAllEmployees());
    }

    private void refreshGoalTable() {
        TableHelper.setItems(goalTable, controller.opGetAllSalesGoals());
    }
}
