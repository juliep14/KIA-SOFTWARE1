package edu.unicauca.concesionaria.Service;

import edu.unicauca.concesionaria.Error.excDatabaseException;
import edu.unicauca.concesionaria.Error.excDuplicateDataException;
import edu.unicauca.concesionaria.Error.excNotFoundException;
import edu.unicauca.concesionaria.Error.excValidationException;
import edu.unicauca.concesionaria.Model.EnumOptions;
import edu.unicauca.concesionaria.Model.enums.PersonState;
import edu.unicauca.concesionaria.Model.enums.SalesGoalState;
import edu.unicauca.concesionaria.Model.enums.SalesGoalType;
import edu.unicauca.concesionaria.Model.clsEmployee;
import edu.unicauca.concesionaria.Model.clsSalesGoal;
import edu.unicauca.concesionaria.Repository.SalesGoalRepository;
import org.springframework.stereotype.Service;

import java.sql.Date;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;

@Service
public class SalesGoalService {

    private final SalesGoalRepository attSalesGoalRepository;
    private final EmployeeService attEmployeeService;

    private HashMap<Integer, clsSalesGoal> attSalesGoals
            = new HashMap<>();

    public SalesGoalService(
            SalesGoalRepository prmSalesGoalRepository,
            EmployeeService prmEmployeeService) {

        this.attSalesGoalRepository = prmSalesGoalRepository;
        this.attEmployeeService = prmEmployeeService;
    }

    // OBTENER UNA META DESDE LA BASE DE DATOS
    private clsSalesGoal opFetchFromDB(int prmId) {

        clsSalesGoal varSalesGoal;

        try {
            varSalesGoal
                    = attSalesGoalRepository.opGetSalesGoalById(prmId);

        } catch (excDatabaseException e) {
            throw new excDatabaseException(
                    "Error al obtener la meta de venta desde BD: ", e);
        }

        if (varSalesGoal == null) {
            throw new excNotFoundException(
                    "Meta de venta no encontrada");
        }

        if (varSalesGoal.getAttEmployee() != null) {

            clsEmployee varEmployee
                    = attEmployeeService.opGetEmployeeById(
                            varSalesGoal.getAttEmployee()
                                    .getAttEmployeeId());

            if (varEmployee != null) {
                varSalesGoal.setAttEmployee(varEmployee);
            }
        }

        opPopulateCompliance(varSalesGoal);

        return varSalesGoal;
    }

    // CALCULAR EL PROGRESO, PORCENTAJE Y ESTADO DE CUMPLIMIENTO
    public void opPopulateCompliance(clsSalesGoal prmGoal) {

        if (prmGoal == null
                || prmGoal.getAttEmployee() == null) {
            return;
        }

        double varAchieved
                = attSalesGoalRepository.opGetAchievedSales(
                        prmGoal.getAttEmployee()
                                .getAttEmployeeId(),
                        prmGoal.getAttStartDate(),
                        prmGoal.getAttEndDate()
                );

        prmGoal.setAttAchievedValue(varAchieved);

        double varPercentage = 0.0;

        if (prmGoal.getAttTargetValue() > 0) {

            varPercentage
                    = (varAchieved / prmGoal.getAttTargetValue()) * 100.0;
        }

        varPercentage
                = Math.round(varPercentage * 100.0) / 100.0;

        prmGoal.setAttCompliancePercentage(varPercentage);

        // Actualizar el estado cuando se alcanza o supera el 100 %.
        if (varPercentage >= 100.0) {

            prmGoal.setAttState(
                    EnumOptions.opValue(SalesGoalState.COMPLETE)
            );
        }
    }

    // CALCULAR FECHA FINAL SEGÚN EL TIPO DE META
    public static Date opCalculateEndDate(
            Date prmStartDate,
            String prmGoalType) {

        if (prmStartDate == null || prmGoalType == null) {
            return null;
        }

        LocalDate varStartDate = prmStartDate.toLocalDate();

        SalesGoalType varGoalType
                = EnumOptions.opFromValue(
                        SalesGoalType.class,
                        prmGoalType);

        if (varGoalType == null) {
            varGoalType = SalesGoalType.MONTHLY;
        }

        LocalDate varEndDate;

        switch (varGoalType) {

            case MONTHLY:
                varEndDate = varStartDate
                        .plusMonths(1)
                        .minusDays(1);
                break;

            case QUARTERLY:
                varEndDate = varStartDate
                        .plusMonths(3)
                        .minusDays(1);
                break;

            case YEARLY:
                varEndDate = varStartDate
                        .plusYears(1)
                        .minusDays(1);
                break;

            default:
                varEndDate = varStartDate
                        .plusMonths(1)
                        .minusDays(1);
                break;
        }

        return Date.valueOf(varEndDate);
    }

    // VALIDAR QUE NO EXISTA OTRA META EN EL MISMO PERÍODO
    private void opValidateActiveGoalByType(
            int prmEmployeeId, String prmGoalType, String prmGoalState, Integer prmExcludedGoalId) {

        // Solo aplica si la meta que se registra o actualiza quedará ACTIVE
        if (EnumOptions.opFromValue(SalesGoalState.class, prmGoalState) != SalesGoalState.ACTIVE) {
            return;
        }

        SalesGoalType varTargetType
                = EnumOptions.opFromValue(SalesGoalType.class, prmGoalType);

        List<clsSalesGoal> varEmployeeGoals
                = attSalesGoalRepository.opGetSalesGoalsByEmployee(prmEmployeeId);

        if (varEmployeeGoals == null) {
            return;
        }

        for (clsSalesGoal varExisting : varEmployeeGoals) {
            // Ignorar la misma meta si estamos en opUpdateSalesGoal
            if (prmExcludedGoalId != null && prmExcludedGoalId.equals(varExisting.getAttSalesGoalId())) {
                continue;
            }

            boolean varIsActive
                    = EnumOptions.opFromValue(SalesGoalState.class, varExisting.getAttState())
                    == SalesGoalState.ACTIVE;

            boolean varSameType
                    = EnumOptions.opFromValue(SalesGoalType.class, varExisting.getAttGoalType())
                    == varTargetType;

            if (varIsActive && varSameType) {
                throw new excValidationException(
                        "El empleado ya tiene una meta activa de tipo " + EnumOptions.opValue(varTargetType));
            }
        }
    }

    // ACTUALIZAR LA CACHÉ DE UNA META
    private void opRefreshCache(int prmId) {

        attSalesGoals.remove(prmId);

        clsSalesGoal varFresh = opFetchFromDB(prmId);

        attSalesGoals.put(prmId, varFresh);
    }

    // REGISTRAR UNA META DE VENTA
    public void opRegisterSalesGoal(
            Integer prmSalesGoalId,
            int prmEmployeeId,
            String prmGoalType,
            double prmTargetValue,
            Date prmStartDate,
            String prmGoalState) {

        // Validar identificador de la meta.
        clsValidations.opValidateId(prmSalesGoalId);

        // Comprobar que no exista el identificador.
        if (prmSalesGoalId != null
                && attSalesGoalRepository
                        .opSalesGoalExist(prmSalesGoalId)) {

            throw new excDuplicateDataException(
                    "Meta de venta ya registrada con ID: "
                    + prmSalesGoalId);
        }

        // Validar empleado.
        clsValidations.opValidateId(prmEmployeeId);

        clsEmployee varEmployee
                = attEmployeeService.opGetEmployeeById(
                        prmEmployeeId);

        // No permitir asignar metas a empleados inactivos.
        if (EnumOptions.opFromValue(
                PersonState.class,
                varEmployee.getAttState()) == PersonState.INACTIVE) {

            throw new excValidationException(
                    "No se puede asignar una meta a un empleado inactivo");
        }

        // Validar información de la meta.
        clsValidations.opValidateGoalType(prmGoalType);

        clsValidations.opValidateTargetValue(
                prmTargetValue);

        clsValidations.opValidateSalesGoalState(
                prmGoalState);

        if (prmStartDate == null) {
            throw new excValidationException(
                    "Error: Fecha de inicio nula");
        }

        // Obtener los valores de las enumeraciones.
        SalesGoalType varGoalType
                = EnumOptions.opFromValue(
                        SalesGoalType.class,
                        prmGoalType);

        SalesGoalState varGoalState
                = EnumOptions.opFromValue(
                        SalesGoalState.class,
                        prmGoalState);

        // Calcular el período de la meta.
        Date varEndDate
                = opCalculateEndDate(
                        prmStartDate,
                        prmGoalType);

        // Validar que no existan metas superpuestas.
        opValidateActiveGoalByType(
                prmEmployeeId,
                EnumOptions.opValue(varGoalType),
                EnumOptions.opValue(varGoalState),
                null);

        // Construir el objeto de la meta.
        clsSalesGoal varTemp = new clsSalesGoal();

        if (prmSalesGoalId != null) {
            varTemp.setAttSalesGoalId(prmSalesGoalId);
        }

        varTemp.setAttEmployee(varEmployee);

        varTemp.setAttGoalType(
                EnumOptions.opValue(varGoalType));

        varTemp.setAttTargetValue(prmTargetValue);

        varTemp.setAttStartDate(prmStartDate);

        varTemp.setAttEndDate(varEndDate);

        varTemp.setAttState(
                EnumOptions.opValue(varGoalState));

        // Guardar la meta.
        try {

            attSalesGoalRepository.opRegisterSalesGoal(
                    varTemp);

        } catch (excDatabaseException e) {

            throw new excDatabaseException(
                    "Error al registrar la meta de venta: ", e);
        }

        if (prmSalesGoalId != null) {
            opRefreshCache(prmSalesGoalId);
        }
    }

    // ACTUALIZAR UNA META EXISTENTE
    public void opUpdateSalesGoal(
            int prmId,
            Double prmTargetValue,
            String prmGoalType,
            Date prmStartDate,
            String prmGoalState) {

        clsValidations.opValidateId(prmId);

        if (!attSalesGoalRepository.opSalesGoalExist(prmId)) {

            throw new excNotFoundException(
                    "Meta de venta no encontrada");
        }

        clsSalesGoal varGoal = opFetchFromDB(prmId);

        if (EnumOptions.opFromValue(
                SalesGoalState.class,
                varGoal.getAttState()) == SalesGoalState.COMPLETE) {

            throw new excValidationException(
                    "No se puede modificar una meta ya completada");
        }

        // Validar los datos recibidos.
        clsValidations.opValidateGoalType(prmGoalType);

        clsValidations.opValidateTargetValue(prmTargetValue);

        clsValidations.opValidateSalesGoalState(prmGoalState);

        if (prmTargetValue != null) {
            varGoal.setAttTargetValue(prmTargetValue);
        }

        if (prmStartDate != null) {
            varGoal.setAttStartDate(prmStartDate);
        }

        if (prmGoalType != null && !prmGoalType.isBlank()) {

            SalesGoalType varGoalType
                    = EnumOptions.opFromValue(
                            SalesGoalType.class,
                            prmGoalType);

            varGoal.setAttGoalType(
                    EnumOptions.opValue(varGoalType));
        }

        // Recalcular la fecha final.
        Date varStartDate
                = varGoal.getAttStartDate() instanceof Date d
                ? d
                : new Date(
                        varGoal.getAttStartDate().getTime());

        Date varEndDate
                = opCalculateEndDate(
                        varStartDate,
                        varGoal.getAttGoalType());

        varGoal.setAttEndDate(varEndDate);

        SalesGoalState varTargetState
                = EnumOptions.opFromValue(
                        SalesGoalState.class,
                        prmGoalState);

        // Validar que el empleado no tenga ya otra meta activa del mismo tipo de período.
        opValidateActiveGoalByType(
                varGoal.getAttEmployee().getAttEmployeeId(),
                varGoal.getAttGoalType(),
                EnumOptions.opValue(varTargetState),
                prmId);

        varGoal.setAttState(EnumOptions.opValue(varTargetState));

        // Actualizar en la base de datos.
        try {

            attSalesGoalRepository.opUpdateSalesGoal(
                    varGoal);

        } catch (excDatabaseException e) {

            throw new excDatabaseException(
                    "Error al actualizar la meta de venta: ", e);
        }

        opRefreshCache(prmId);
    }

    // CONSULTAR TODAS LAS METAS
    public List<clsSalesGoal> opGetAllSalesGoals() {

        try {

            List<clsSalesGoal> varList
                    = attSalesGoalRepository.opGetAllSalesGoals();

            for (clsSalesGoal varGoal : varList) {

                if (varGoal.getAttEmployee() != null) {
                    try {
                        clsEmployee varEmployee
                                = attEmployeeService.opGetEmployeeById(
                                        varGoal.getAttEmployee()
                                                .getAttEmployeeId());
                        if (varEmployee != null) {
                            varGoal.setAttEmployee(varEmployee);
                        }
                    } catch (RuntimeException ignored) {

                    }
                }

                opPopulateCompliance(varGoal);
            }

            return varList;

        } catch (excDatabaseException e) {

            throw new excDatabaseException(
                    "Error al obtener las metas de venta: ", e);
        }
    }

    // CONSULTAR LAS METAS DE UN EMPLEADO ESPECÍFICO
    public List<clsSalesGoal> opGetSalesGoalsByEmployee(
            int prmEmployeeId) {

        clsValidations.opValidateId(prmEmployeeId);

        // Comprobar que el empleado exista.
        attEmployeeService.opGetEmployeeById(
                prmEmployeeId);

        try {

            List<clsSalesGoal> varList
                    = attSalesGoalRepository
                            .opGetSalesGoalsByEmployee(
                                    prmEmployeeId);

            for (clsSalesGoal varGoal : varList) {

                clsEmployee varEmployee
                        = attEmployeeService.opGetEmployeeById(
                                prmEmployeeId);

                varGoal.setAttEmployee(varEmployee);

                opPopulateCompliance(varGoal);
            }

            return varList;

        } catch (excDatabaseException e) {

            throw new excDatabaseException(
                    "Error al consultar las metas del empleado: ", e);
        }
    }

    // CONSULTAR EL TOTAL DE VENTAS DE UN EMPLEADO
    public double opGetEmployeeTotalSales(int prmEmpId) {

        clsValidations.opValidateId(prmEmpId);

        return attSalesGoalRepository.opGetAchievedSales(
                prmEmpId,
                null,
                null);
    }
}
