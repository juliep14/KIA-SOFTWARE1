package edu.unicauca.concesionaria.Repository;

import edu.unicauca.concesionaria.Error.excDatabaseException;
import edu.unicauca.concesionaria.Model.clsVehicle;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias de la capa de persistencia VehicleRepository con JdbcTemplate simulado.
 */
@ExtendWith(MockitoExtension.class)
public class VehicleRepositoryTest {

    @Mock
    private JdbcTemplate jdbcTemplate;

    @InjectMocks
    private VehicleRepository vehicleRepository;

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

    @Test
    @DisplayName("Debe registrar un vehículo correctamente en la base de datos")
    void testOpRegisterVehicle_Success() {
        when(jdbcTemplate.update(anyString(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(1);

        assertDoesNotThrow(() -> vehicleRepository.opRegisterVehicle(mockVehicle));

        verify(jdbcTemplate, times(1)).update(
                anyString(),
                eq(1), eq("Sportage 2025"), eq(2025), eq("SUV"), eq("gasoline"),
                eq("standard"), eq("ABC123"), eq(0.0), eq("new"), eq("available"), eq("Blanco Aurora")
        );
    }

    @Test
    @DisplayName("Debe lanzar excDatabaseException si falla la inserción en base de datos")
    void testOpRegisterVehicle_ThrowsException() {
        when(jdbcTemplate.update(anyString(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any()))
                .thenThrow(new DataAccessException("DB failure") {});

        assertThrows(excDatabaseException.class, () -> vehicleRepository.opRegisterVehicle(mockVehicle));
    }

    @Test
    @DisplayName("Debe verificar si la placa existe en la base de datos")
    void testOpPlateExist() {
        when(jdbcTemplate.queryForObject(anyString(), eq(Integer.class), eq("ABC123")))
                .thenReturn(1);
        when(jdbcTemplate.queryForObject(anyString(), eq(Integer.class), eq("XYZ987")))
                .thenReturn(0);

        assertTrue(vehicleRepository.opPlateExist("ABC123"));
        assertFalse(vehicleRepository.opPlateExist("XYZ987"));
    }

    @Test
    @DisplayName("Debe actualizar la unidad correctamente en base de datos")
    void testOpUpdateVehicle_Success() {
        when(jdbcTemplate.update(anyString(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(1);

        assertDoesNotThrow(() -> vehicleRepository.opUpdateVehicle(mockVehicle));

        verify(jdbcTemplate, times(1)).update(
                anyString(),
                eq("Sportage 2025"), eq(2025), eq("SUV"), eq("gasoline"),
                eq("standard"), eq("ABC123"), eq(0.0), eq("new"), eq("available"), eq("Blanco Aurora"), eq(1)
        );
    }

    @Test
    @DisplayName("Debe cambiar el estado de la unidad correctamente")
    void testOpUpdateVehicleStatus_Success() {
        when(jdbcTemplate.update(anyString(), eq("maintenance"), eq(1))).thenReturn(1);

        assertDoesNotThrow(() -> vehicleRepository.opUpdateVehicleStatus(1, "maintenance"));
        verify(jdbcTemplate, times(1)).update(anyString(), eq("maintenance"), eq(1));
    }

    @Test
    @DisplayName("Debe retornar la unidad encontrada por ID")
    void testOpGetVehicleById_Found() {
        when(jdbcTemplate.query(anyString(), any(RowMapper.class), eq(1)))
                .thenReturn(List.of(mockVehicle));

        clsVehicle result = vehicleRepository.opGetVehicleById(1);

        assertNotNull(result);
        assertEquals(1, result.getAttVehicleId());
        assertEquals("Sportage 2025", result.getAttModel());
    }

    @Test
    @DisplayName("Debe retornar null cuando la unidad no existe por ID")
    void testOpGetVehicleById_NotFound() {
        when(jdbcTemplate.query(anyString(), any(RowMapper.class), eq(999)))
                .thenReturn(Collections.emptyList());

        assertNull(vehicleRepository.opGetVehicleById(999));
    }

    @Test
    @DisplayName("Debe listar todas las unidades registradas")
    void testOpGetAllVehicles_Success() {
        when(jdbcTemplate.query(anyString(), any(RowMapper.class)))
                .thenReturn(List.of(mockVehicle));

        List<clsVehicle> list = vehicleRepository.opGetAllVehicles();

        assertNotNull(list);
        assertEquals(1, list.size());
        assertEquals("ABC123", list.get(0).getAttLicensePlate());
    }
}
