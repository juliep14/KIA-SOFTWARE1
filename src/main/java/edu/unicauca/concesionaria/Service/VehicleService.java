package edu.unicauca.concesionaria.Service;

import edu.unicauca.concesionaria.Error.excDatabaseException;
import edu.unicauca.concesionaria.Error.excDuplicateDataException;
import edu.unicauca.concesionaria.Error.excNotFoundException;
import edu.unicauca.concesionaria.Model.EnumOptions;
import edu.unicauca.concesionaria.Model.enums.VehicleCategory;
import edu.unicauca.concesionaria.Model.enums.VehicleCondition;
import edu.unicauca.concesionaria.Model.enums.VehicleFuelType;
import edu.unicauca.concesionaria.Model.enums.VehicleStatus;
import edu.unicauca.concesionaria.Model.clsVehicle;
import edu.unicauca.concesionaria.Repository.VehicleRepository;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;

@Service
public class VehicleService {

    private final VehicleRepository attVehicleRepository;
    private HashMap<Integer, clsVehicle> attVehicles = new HashMap<>();

    public VehicleService(VehicleRepository prmVehicleRepository) {
        this.attVehicleRepository = prmVehicleRepository;
    }

    private clsVehicle opFetchFromDB(int prmId) {
        clsVehicle varVehicle;
        try {
            varVehicle = attVehicleRepository.opGetVehicleById(prmId);
        } catch (excDatabaseException e) {
            throw new excDatabaseException("Error al obtener el vehiculo desde BD: ", e);
        }
        if (varVehicle == null) {
            throw new excNotFoundException("Vehiculo no encontrado");
        }
        return varVehicle;
    }

    private String opNormalizePlate(String prmPlate) {
        return prmPlate == null ? null : prmPlate.trim().toUpperCase();
    }

    public void opRegisterVehicle(int prmId, String prmModel, int prmYear, String prmBodyType,
            String prmFuelType, String prmCategory, String prmLicensePlate,
            Double prmMileage, String prmCondition, String prmColor, String prmStatus) {

        clsValidations.opValidateId(prmId);

        if (attVehicleRepository.opVehicleExist(prmId)) {
            throw new excDuplicateDataException("Vehiculo ya registrado");
        }

        String varPlate = opNormalizePlate(prmLicensePlate);

        clsValidations.opValidateAlphanumericField(prmModel, "el modelo", 1, 25);
        clsValidations.opValidateYear(prmYear);
        clsValidations.opValidateAlphanumericField(prmBodyType, "la carrocería", 2, 25);
        clsValidations.opValidateVehicleFuelType(prmFuelType);
        clsValidations.opValidateVehicleCategory(prmCategory);
        clsValidations.opValidateLicensePlate(varPlate);
        clsValidations.opValidatePositiveNumber(prmMileage, "el kilometraje");
        clsValidations.opValidateUnitCondition(prmCondition);

        if (prmColor != null && !prmColor.isBlank()) {
            clsValidations.opValidateName(prmColor, 0, 15);
        }

        clsValidations.opValidateUnitStatus(prmStatus);

        if (attVehicleRepository.opPlateExist(varPlate)) {
            throw new excDuplicateDataException("La placa ya está en uso");
        }

        clsVehicle varTemp = new clsVehicle();
        varTemp.setAttVehicleId(prmId);
        varTemp.setAttModel(prmModel.trim());
        varTemp.setAttYear(prmYear);
        varTemp.setAttBodyType(prmBodyType.trim());
        varTemp.setAttFuelType(EnumOptions.opValue(EnumOptions.opFromValue(VehicleFuelType.class, prmFuelType)));
        varTemp.setAttCategory(EnumOptions.opValue(EnumOptions.opFromValue(VehicleCategory.class, prmCategory)));
        varTemp.setAttLicensePlate(varPlate);
        varTemp.setAttMileage(prmMileage);
        varTemp.setAttCondition(EnumOptions.opValue(EnumOptions.opFromValue(VehicleCondition.class, prmCondition)));
        varTemp.setAttStatus(EnumOptions.opValue(EnumOptions.opFromValue(VehicleStatus.class, prmStatus)));
        varTemp.setAttColor(prmColor == null || prmColor.isBlank() ? null : prmColor.trim());

        try {
            attVehicleRepository.opRegisterVehicle(varTemp);
        } catch (excDatabaseException e) {
            throw new excDatabaseException("Error al registrar vehiculo: ", e);
        }
        attVehicles.remove(prmId);
    }

    public void opUpdateVehicle(int prmId, String prmModel, Integer prmYear, String prmBodyType,
            String prmLicensePlate, Double prmMileage, String prmColor,
            String prmStatus) {

        clsValidations.opValidateId(prmId);

        if (!attVehicleRepository.opVehicleExist(prmId)) {
            throw new excNotFoundException("Vehiculo no encontrado");
        }

        String varPlate = opNormalizePlate(prmLicensePlate);

        clsValidations.opValidateYear(prmYear);
        clsValidations.opValidateAlphanumericField(prmModel, "el modelo", 1, 25);
        clsValidations.opValidateAlphanumericField(prmBodyType, "la carrocería", 2, 25);
        clsValidations.opValidateLicensePlate(varPlate);
        clsValidations.opValidatePositiveNumber(prmMileage, "el kilometraje");
        clsValidations.opValidateUnitStatus(prmStatus);

        if (attVehicleRepository.opPlateExistInOtherVehicle(varPlate, prmId)) {
            throw new excDuplicateDataException("La placa ya está en uso");
        }

        clsVehicle varTemp = opFetchFromDB(prmId);
        varTemp.setAttYear(prmYear);
        varTemp.setAttModel(prmModel.trim());
        varTemp.setAttBodyType(prmBodyType.trim());
        varTemp.setAttLicensePlate(varPlate);
        varTemp.setAttMileage(prmMileage);
        varTemp.setAttColor(prmColor == null || prmColor.isBlank() ? null : prmColor.trim());
        varTemp.setAttStatus(EnumOptions.opValue(EnumOptions.opFromValue(VehicleStatus.class, prmStatus)));

        try {
            attVehicleRepository.opUpdateVehicle(varTemp);
        } catch (excDatabaseException e) {
            throw new excDatabaseException("Error al actualizar vehiculo: ", e);
        }

        attVehicles.put(prmId, varTemp);
    }

    public List<clsVehicle> opGetAllVehicles() {

        try {
            return attVehicleRepository.opGetAllVehicles();
        } catch (excDatabaseException e) {
            throw new excDatabaseException("Error al obtener vehiculos: ", e);
        }

    }

    public clsVehicle opGetVehicleById(int prmId) {

        clsValidations.opValidateId(prmId);

        clsVehicle varVehicle = attVehicles.get(prmId);
        if (varVehicle != null) {
            return varVehicle;
        }

        varVehicle = opFetchFromDB(prmId);
        attVehicles.put(prmId, varVehicle);
        return varVehicle;
    }

}
