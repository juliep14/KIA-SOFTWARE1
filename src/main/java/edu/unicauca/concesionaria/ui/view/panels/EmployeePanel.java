
package edu.unicauca.concesionaria.ui.view.panels;

import edu.unicauca.concesionaria.Controller.clsController;
import edu.unicauca.concesionaria.Model.EmployeePermission;
import edu.unicauca.concesionaria.Model.enums.EmployeeRole;
import edu.unicauca.concesionaria.Model.EnumOptions;
import edu.unicauca.concesionaria.Model.enums.PersonState;
import edu.unicauca.concesionaria.Model.clsEmployee;
import edu.unicauca.concesionaria.ui.util.TableHelper;
import edu.unicauca.concesionaria.ui.util.UiKit;

import javafx.scene.control.ComboBox;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TitledPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

import java.util.Collection;
import java.util.stream.Collectors;

public class EmployeePanel {

    private final clsController controller;
    private final TableView<clsEmployee> table = TableHelper.create();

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
                TableHelper.col("Estado", e -> EnumOptions.opDisplay(PersonState.class, e.getAttState()))
        );

        // Cargar datos iniciales
        refreshTable();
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
                    EnumOptions.opValue(state.getValue())
            );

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
                    EnumOptions.opValue(state.getValue())
            );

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
                                : "Error al obtener fecha"
                ));
            }

            clearForm.run();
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
                    }
                }
            });

            return row;
        });

        TitledPane empFormSection = UiKit.section("Formulario de Empleado", form);
        empFormSection.setExpanded(true);

        table.setPrefHeight(300);

        VBox box = UiKit.panelVBox(
                UiKit.title("Gestión de Empleados"),
                UiKit.muted("Roles Gerente/Vendedor (un solo gerente). Teléfono único."),
                empFormSection,
                UiKit.buttonRow(registerBtn, updateBtn, searchBtn),
                table
        );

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
}
