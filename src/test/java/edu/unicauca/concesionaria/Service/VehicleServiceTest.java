package edu.unicauca.concesionaria.Service;

import edu.unicauca.concesionaria.Error.excDuplicateDataException;
import edu.unicauca.concesionaria.Error.excNotFoundException;
import edu.unicauca.concesionaria.Error.excValidationException;
import edu.unicauca.concesionaria.Model.clsVehicle;
import edu.unicauca.concesionaria.Repository.VehicleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias de VehicleService basadas en las especificaciones
 * de HU-02 (Registrar Unidad) y HU-03 (Modificar Unidad).
 */
@ExtendWith(MockitoExtension.class)
public class VehicleServiceTest {

    @Mock
    private VehicleRepository vehicleRepository;

    @InjectMocks
    private VehicleService vehicleService;

    private clsVehicle mockVehicle;

    @BeforeEach
    void setUp() {
        mockVehicle = new clsVehicle();
        mockVehicle.setAttVehicleId(1);
        mockVehicle.setAttModel("Sportage 2025");
        mockVehicle.setAttYear(2025);
        mockVehicle.setAttBodyType("SUV");
        mockVehicle.setAttFuelType("gasoline");
        mockVehicle.setAttCategory("standard");
        mockVehicle.setAttLicensePlate("ABC123");
        mockVehicle.setAttMileage(0.0);
        mockVehicle.setAttCondition("new");
        mockVehicle.setAttStatus("available");
        mockVehicle.setAttColor("Blanco Aurora");
    }

    // ==================== HU-02: REGISTRAR UNIDAD ====================

    @Test
    @DisplayName("PU-01 (HU-02): Registro exitoso de la unidad en el inventario")
    void testOpRegisterVehicle_SuccessfulRegistration() {
        when(vehicleRepository.opVehicleExist(1)).thenReturn(false);
        when(vehicleRepository.opPlateExist("ABC123")).thenReturn(false);

        assertDoesNotThrow(() -> vehicleService.opRegisterVehicle(
                1, "Sportage 2025", 2025, "SUV", "gasoline", "standard",
                "ABC123", 0.0, "new", "Blanco Aurora", "available"
        ));

        verify(vehicleRepository, times(1)).opRegisterVehicle(any(clsVehicle.class));
    }

    @Test
    @DisplayName("PU-02 (HU-02): Datos obligatorios incompletos (modelo, placa, color nulos/vacíos)")
    void testOpRegisterVehicle_IncompleteMandatoryData() {
        assertThrows(excValidationException.class, () -> vehicleService.opRegisterVehicle(
                1, "", 2025, "SUV", "gasoline", "standard",
                "", 0.0, "new", null, "available"
        ));

        verify(vehicleRepository, never()).opRegisterVehicle(any());
    }

    @Test
    @DisplayName("PU-03 (HU-02): Rechazar registro por placa duplicada")
    void testOpRegisterVehicle_DuplicatePlate() {
        when(vehicleRepository.opVehicleExist(1)).thenReturn(false);
        when(vehicleRepository.opPlateExist("ABC123")).thenReturn(true);

        assertThrows(excDuplicateDataException.class, () -> vehicleService.opRegisterVehicle(
                1, "Sportage 2025", 2025, "SUV", "gasoline", "standard",
                "abc123", 0.0, "new", "Blanco", "available"
        ));

        verify(vehicleRepository, never()).opRegisterVehicle(any());
    }
/*
    @Test
    @DisplayName("PU-04 (HU-02): Rechazar registro por ID de unidad repetido")
    void testOpRegisterVehicle_DuplicateId() {
        when(vehicleRepository.opVehicleExist(1)).thenReturn(true);

        assertThrows(excDuplicateDataException.class, () -> vehicleService.opRegisterVehicle(
                1, "Seltos 2025", 2025, "SUV", "gasoline", "standard",
                "XYZ987", 0.0, "new", "Gris", "available"
        ));

        verify(vehicleRepository, never()).opRegisterVehicle(any());
    }

    @Test
    @DisplayName("PU-05 (HU-02): Rechazar formato de placa inválido (diferente de 6 caracteres)")
    void testOpRegisterVehicle_InvalidPlateFormat() {
        assertThrows(excValidationException.class, () -> vehicleService.opRegisterVehicle(
                1, "Sportage 2025", 2025, "SUV", "gasoline", "standard",
                "AB123", 0.0, "new", "Negro", "available"
        ));
    }

    @Test
    @DisplayName("PU-06 (HU-02): Rechazar tipo de combustible no permitido (ej. diesel)")
    void testOpRegisterVehicle_InvalidFuelType() {
        assertThrows(excValidationException.class, () -> vehicleService.opRegisterVehicle(
                1, "Sportage 2025", 2025, "SUV", "diesel", "standard",
                "ABC123", 0.0, "new", "Blanco", "available"
        ));
    }

    @Test
    @DisplayName("PU-08 (HU-02): Rechazar año fuera del rango permitido (menor a 1990)")
    void testOpRegisterVehicle_YearOutOfRange() {
        assertThrows(excValidationException.class, () -> vehicleService.opRegisterVehicle(
                1, "Sportage 2025", 1980, "SUV", "gasoline", "standard",
                "ABC123", 0.0, "new", "Blanco", "available"
        ));
    }

    @Test
    @DisplayName("PU-09 (HU-02): Rechazar kilometraje negativo")
    void testOpRegisterVehicle_NegativeMileage() {
        assertThrows(excValidationException.class, () -> vehicleService.opRegisterVehicle(
                1, "Sportage 2025", 2025, "SUV", "gasoline", "standard",
                "ABC123", -5.0, "new", "Blanco", "available"
        ));
    }

    @Test
    @DisplayName("PU-10 (HU-02): Rechazar registro con ID igual o menor a cero")
    void testOpRegisterVehicle_ZeroOrNegativeId() {
        assertThrows(excValidationException.class, () -> vehicleService.opRegisterVehicle(
                0, "Sportage 2025", 2025, "SUV", "gasoline", "standard",
                "ABC123", 0.0, "new", "Blanco", "available"
        ));
    }

    // ==================== HU-03: MODIFICAR UNIDAD ====================

    @Test
    @DisplayName("PU-11 (HU-03): Actualización exitosa de la unidad")
    void testOpUpdateVehicle_SuccessfulUpdate() {
        when(vehicleRepository.opGetVehicleById(1)).thenReturn(mockVehicle);

        assertDoesNotThrow(() -> vehicleService.opUpdateVehicle(
                1, "Sportage 2025", 2025, "SUV", "gasoline", "standard",
                "ABC123", 100.0, "used", "Azul Gravity", "available"
        ));

        verify(vehicleRepository, times(1)).opUpdateVehicle(any(clsVehicle.class));
    }

    @Test
    @DisplayName("PU-12 (HU-03): Lanzar excNotFoundException si la unidad no existe al modificar")
    void testOpUpdateVehicle_NotFound() {
        when(vehicleRepository.opGetVehicleById(999)).thenReturn(null);

        assertThrows(excNotFoundException.class, () -> vehicleService.opUpdateVehicle(
                999, "Seltos", 2025, "SUV", "gasoline", "standard",
                "XYZ987", 0.0, "new", "Azul", "available"
        ));

        verify(vehicleRepository, never()).opUpdateVehicle(any());
    }
*/
    /*
    @Test
    @DisplayName("PU-13 (HU-03): Cambio de estado exitoso de la unidad (available -> maintenance)")
    void testOpChangeVehicleStatus_Success() {
        when(vehicleRepository.opGetVehicleById(1)).thenReturn(mockVehicle);

        assertDoesNotThrow(() -> vehicleService.opChangeVehicleStatus(1, "maintenance"));

        verify(vehicleRepository, times(1)).opUpdateVehicleStatus(1, "maintenance");
    }

    @Test
    @DisplayName("PU-14 (HU-03): Rechazar modificación si la nueva placa ya la usa otra unidad")
    void testOpUpdateVehicle_PlateUsedByAnotherVehicle() {
        when(vehicleRepository.opGetVehicleById(2)).thenReturn(mockVehicle);
        when(vehicleRepository.opPlateExistInOtherVehicle("ABC123", 2)).thenReturn(true);

        assertThrows(excDuplicateDataException.class, () -> vehicleService.opUpdateVehicle(
                2, null, null, null, null, null,
                "ABC123", null, null, null, null
        ));

        verify(vehicleRepository, never()).opUpdateVehicle(any());
    }

    @Test
    @DisplayName("PU-18 (HU-03): Rechazar cambio de estado con valor no permitido (ej. broken)")
    void testOpChangeVehicleStatus_InvalidStatus() {
        when(vehicleRepository.opGetVehicleById(1)).thenReturn(mockVehicle);

        assertThrows(excValidationException.class, () -> vehicleService.opChangeVehicleStatus(1, "broken"));

        verify(vehicleRepository, never()).opUpdateVehicleStatus(anyInt(), anyString());
    }

    @Test
    @DisplayName("PU-19 (HU-03): Lanzar excNotFoundException al cambiar estado de unidad inexistente")
    void testOpChangeVehicleStatus_NotFound() {
        when(vehicleRepository.opGetVehicleById(999)).thenReturn(null);

        assertThrows(excNotFoundException.class, () -> vehicleService.opChangeVehicleStatus(999, "maintenance"));

        verify(vehicleRepository, never()).opUpdateVehicleStatus(anyInt(), anyString());
    }*/
}
