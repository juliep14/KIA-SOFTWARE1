
package edu.unicauca.concesionaria.ui.view.panels;

import edu.unicauca.concesionaria.Model.EnumOptions;
import edu.unicauca.concesionaria.Model.clsSalesGoal;
import edu.unicauca.concesionaria.Model.enums.SalesGoalState;
import edu.unicauca.concesionaria.Model.enums.SalesGoalType;
import edu.unicauca.concesionaria.Service.MySalesGoalService;
import edu.unicauca.concesionaria.ui.util.TableHelper;
import edu.unicauca.concesionaria.ui.util.UiKit;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.layout.VBox;

public class MySalesGoalPanel {

    private final MySalesGoalService service;

    private final TableView<clsSalesGoal> goalTable =
            TableHelper.create();

    private final Label lblMessage = new Label();

    public MySalesGoalPanel(MySalesGoalService service) {

        this.service = service;

        // Columnas de las metas
        goalTable.getColumns().addAll(

                TableHelper.col("ID Meta",
                        g -> String.valueOf(
                                g.getAttSalesGoalId())),

                TableHelper.col("Tipo",
                        g -> EnumOptions.opDisplay(
                                SalesGoalType.class,
                                g.getAttGoalType())),

                TableHelper.col("Meta ($)",
                        g -> String.format("%,.2f",
                                g.getAttTargetValue())),

                TableHelper.col("Total vendido ($)",
                        g -> String.format("%,.2f",
                                g.getAttAchievedValue())),

                TableHelper.col("% Cumplimiento",
                        g -> String.format("%.2f%%",
                                g.getAttCompliancePercentage())),

                TableHelper.col("Fecha inicio",
                        g -> g.getAttStartDate() != null
                                ? String.valueOf(
                                        g.getAttStartDate())
                                : ""),

                TableHelper.col("Fecha fin",
                        g -> g.getAttEndDate() != null
                                ? String.valueOf(
                                        g.getAttEndDate())
                                : ""),

                TableHelper.col("Estado",
                        g -> EnumOptions.opDisplay(
                                SalesGoalState.class,
                                g.getAttState()))
        );

        goalTable.setPrefHeight(350);
    }

    public VBox getContent() {

        Button btnConsult =
                UiKit.primaryButton("Consultar mis metas");

        Button btnClear =
                UiKit.secondaryButton("Limpiar");

        btnConsult.setOnAction(event -> {

            try {
                var goals = service.opGetMySalesGoals();

                TableHelper.setItems(goalTable, goals);

                if (goals.isEmpty()) {
                    lblMessage.setText(
                            "Todavía no tienes metas asignadas.");
                } else {
                    lblMessage.setText(
                            "Se encontraron " + goals.size()
                            + " metas asignadas.");
                }

            } catch (Exception e) {

                goalTable.getItems().clear();

                lblMessage.setText(
                        "No fue posible consultar tus metas.");
            }
        });

        btnClear.setOnAction(event -> {
            goalTable.getItems().clear();
            lblMessage.setText("");
        });

        return UiKit.panelVBox(

                UiKit.title("Mis metas comerciales"),

                UiKit.muted(
                        "Consulta tus metas de ventas, el total "
                        + "vendido y tu porcentaje de cumplimiento."),

                UiKit.buttonRow(btnConsult, btnClear),

                lblMessage,

                UiKit.title("Resultados de mis metas"),

                goalTable
        );
    }
}
