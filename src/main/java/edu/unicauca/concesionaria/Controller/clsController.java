
package edu.unicauca.concesionaria.Controller;

import edu.unicauca.concesionaria.Model.clsCustomer;
import edu.unicauca.concesionaria.Model.EmployeePermission;
import edu.unicauca.concesionaria.Model.clsEmployee;
import edu.unicauca.concesionaria.Model.clsSalesGoal;
import edu.unicauca.concesionaria.Model.clsVehicle;

import edu.unicauca.concesionaria.Service.CustomerService;
import edu.unicauca.concesionaria.Service.EmployeeService;
import edu.unicauca.concesionaria.Service.SalesGoalService;
import edu.unicauca.concesionaria.Service.VehicleService;

import org.springframework.stereotype.Component;

import java.sql.Date;
import java.util.List;

@Component
public class clsController {

    private final CustomerService attCustomerService;
    private final EmployeeService attEmployeeService;
    private final SalesGoalService attSalesGoalService;
    private final VehicleService attVehicleService;

    public clsController(
            CustomerService prmCustomerService,
            EmployeeService prmEmployeeService,
            SalesGoalService prmSalesGoalService,
            VehicleService prmVehicleService) {

        this.attCustomerService = prmCustomerService;
        this.attEmployeeService = prmEmployeeService;
        this.attSalesGoalService = prmSalesGoalService;
        this.attVehicleService = prmVehicleService;
    }

    // region EMPLOYEE

    public void opRegisterEmployee(
            int prmIdEmployee,
            String prmName,
            String prmPhone,
            double prmSalary,
            Date prmHireDate,
            String prmRole,
            String prmState) {

        attEmployeeService.opRegisterEmployee(
                prmIdEmployee,
                prmName,
                prmPhone,
                prmSalary,
                prmHireDate,
                prmRole,
                prmState);
    }

    public void opUpdateEmployee(
            int prmId,
            String prmName,
            String prmPhone,
            Double prmSalary,
            String prmState) {

        attEmployeeService.opUpdateEmployee(
                prmId,
                prmName,
                prmPhone,
                prmSalary,
                prmState);
    }

    public clsEmployee opGetEmployeeById(int prmId) {
        return attEmployeeService.opGetEmployeeById(prmId);
    }

    public List<clsEmployee> opGetAllEmployees() {
        return attEmployeeService.opGetAllEmployees();
    }

    public List<EmployeePermission> opGetPermissionsByRole(
            String prmRole) {

        return attEmployeeService.opGetPermissionsByRole(prmRole);
    }

    public List<EmployeePermission> opGetPermissions(
            int prmEmployeeId) {

        return attEmployeeService.opGetPermissions(prmEmployeeId);
    }

    public boolean opHasPermission(
            int prmEmployeeId,
            EmployeePermission prmPermission) {

        return attEmployeeService.opHasPermission(
                prmEmployeeId,
                prmPermission);
    }

    // endregion

    // region CUSTOMER

    public void opRegisterCustomer(
            int prmId,
            String prmName,
            String prmPhone,
            String prmEmail,
            String prmState) {

        attCustomerService.opRegisterCustomer(
                prmId,
                prmName,
                prmPhone,
                prmEmail,
                prmState);
    }

    public void opUpdateCustomer(
            int prmId,
            String prmName,
            String prmPhone,
            String prmEmail,
            String prmState) {

        attCustomerService.opUpdateCustomer(
                prmId,
                prmName,
                prmPhone,
                prmEmail,
                prmState);
    }

    public List<clsCustomer> opGetAllCustomers() {
        return attCustomerService.opGetAllCustomers();
    }

    // endregion

    // region SALESGOAL

    // REGISTRAR META
    public void opRegisterSalesGoal(
            int prmSalesGoalId,
            int prmIdEmployee,
            String prmGoalType,
            double prmTargetValue,
            Date prmStartDate,
            String prmGoalState) {

        attSalesGoalService.opRegisterSalesGoal(
                prmSalesGoalId,
                prmIdEmployee,
                prmGoalType,
                prmTargetValue,
                prmStartDate,
                prmGoalState);
    }

    // ACTUALIZAR META
    public void opUpdateSalesGoal(
            int prmId,
            Double prmTargetValue,
            String prmGoalType,
            Date prmStartDate,
            String prmGoalState) {

        attSalesGoalService.opUpdateSalesGoal(
                prmId,
                prmTargetValue,
                prmGoalType,
                prmStartDate,
                prmGoalState);
    }

    // CONSULTAR TODAS LAS METAS
    public List<clsSalesGoal> opGetAllSalesGoals() {

        return attSalesGoalService.opGetAllSalesGoals();
    }

    // CONSULTAR METAS DE UN EMPLEADO ESPECÍFICO
    public List<clsSalesGoal> opGetSalesGoalsByEmployee(
            int prmEmployeeId) {

        return attSalesGoalService.opGetSalesGoalsByEmployee(
                prmEmployeeId);
    }

    // CONSULTAR TOTAL DE VENTAS DE UN EMPLEADO
    public double opGetEmployeeTotalSales(int prmEmployeeId) {

        return attSalesGoalService.opGetEmployeeTotalSales(
                prmEmployeeId);
    }

    // endregion

    // region VEHICLE

    public void opRegisterVehicle(
            Integer prmId,
            String prmModel,
            Integer prmYear,
            String prmBodyType,
            String prmFuelType,
            String prmCategory,
            String prmLicensePlate,
            Double prmMileage,
            String prmCondition,
            String prmColor,
            String prmStatus) {

        attVehicleService.opRegisterVehicle(
                prmId,
                prmModel,
                prmYear,
                prmBodyType,
                prmFuelType,
                prmCategory,
                prmLicensePlate,
                prmMileage,
                prmCondition,
                prmColor,
                prmStatus);
    }

    public void opUpdateVehicle(
            int prmId,
            Integer prmYear,
            String prmModel,
            String prmBodyType,
            String prmLicensePlate,
            Double prmMileage,
            String prmColor,
            String prmStatus) {

        attVehicleService.opUpdateVehicle(
                prmId,
                prmModel,
                prmYear,
                prmBodyType,
                prmLicensePlate,
                prmMileage,
                prmColor,
                prmStatus);
    }

    public clsVehicle opGetVehicleById(int prmId) {
        return attVehicleService.opGetVehicleById(prmId);
    }

    public List<clsVehicle> opGetAllVehicles() {
        return attVehicleService.opGetAllVehicles();
    }

    // endregion
}
