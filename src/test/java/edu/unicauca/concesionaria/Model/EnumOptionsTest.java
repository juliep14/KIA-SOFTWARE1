package edu.unicauca.concesionaria.Model;

import edu.unicauca.concesionaria.Model.enums.EmployeeRole;
import edu.unicauca.concesionaria.Model.enums.PersonState;
import edu.unicauca.concesionaria.Model.enums.SalesGoalState;
import edu.unicauca.concesionaria.Model.enums.SalesGoalType;
import edu.unicauca.concesionaria.Model.enums.VehicleCategory;
import edu.unicauca.concesionaria.Model.enums.VehicleCondition;
import edu.unicauca.concesionaria.Model.enums.VehicleFuelType;
import edu.unicauca.concesionaria.Model.enums.VehicleStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EnumOptionsTest {

    @Test
    @DisplayName("El valor persistido es el nombre del enum en minúsculas")
    void testOpValue() {
        assertEquals("manager", EnumOptions.opValue(EmployeeRole.MANAGER));
        assertEquals("seller", EnumOptions.opValue(EmployeeRole.SELLER));
        assertEquals("active", EnumOptions.opValue(PersonState.ACTIVE));
        assertEquals("inactive", EnumOptions.opValue(PersonState.INACTIVE));
        assertEquals("monthly", EnumOptions.opValue(SalesGoalType.MONTHLY));
        assertEquals("complete", EnumOptions.opValue(SalesGoalState.COMPLETE));
        assertEquals("electric", EnumOptions.opValue(VehicleFuelType.ELECTRIC));
        assertEquals("luxury", EnumOptions.opValue(VehicleCategory.LUXURY));
        assertEquals("used", EnumOptions.opValue(VehicleCondition.USED));
        assertEquals("maintenance", EnumOptions.opValue(VehicleStatus.MAINTENANCE));
        assertNull(EnumOptions.opValue(null));
    }

    @Test
    @DisplayName("Debe convertir desde el valor persistido sin distinguir mayúsculas ni espacios")
    void testOpFromValue() {
        assertEquals(VehicleStatus.MAINTENANCE,
                EnumOptions.opFromValue(VehicleStatus.class, " maintenance "));
        assertEquals(EmployeeRole.MANAGER,
                EnumOptions.opFromValue(EmployeeRole.class, "MANAGER"));
        assertEquals(PersonState.ACTIVE,
                EnumOptions.opFromValue(PersonState.class, "Active"));
    }

    @Test
    @DisplayName("Debe retornar null cuando el valor o el tipo no existen")
    void testOpFromValueNotFound() {
        assertNull(EnumOptions.opFromValue(VehicleStatus.class, "broken"));
        assertNull(EnumOptions.opFromValue(VehicleStatus.class, null));
        assertNull(EnumOptions.opFromValue(null, "available"));
    }

    @Test
    @DisplayName("Debe mostrar la etiqueta amigable y conservar valores desconocidos")
    void testOpDisplay() {
        assertEquals("Disponible", EnumOptions.opDisplay(VehicleStatus.class, "available"));
        assertEquals("Mantenimiento", EnumOptions.opDisplay(VehicleStatus.class, "maintenance"));
        assertEquals("valor-raro", EnumOptions.opDisplay(VehicleStatus.class, "valor-raro"));
        assertEquals("", EnumOptions.opDisplay(VehicleStatus.class, null));
    }

    @Test
    @DisplayName("Cada enum debe presentar su etiqueta visible")
    void testDisplayLabels() {
        assertEquals("Gerente", EmployeeRole.MANAGER.toString());
        assertEquals("Vendedor", EmployeeRole.SELLER.toString());
        assertEquals("Activo", PersonState.ACTIVE.toString());
        assertEquals("Mensual", SalesGoalType.MONTHLY.toString());
        assertEquals("Completada", SalesGoalState.COMPLETE.toString());
        assertEquals("Eléctrico", VehicleFuelType.ELECTRIC.toString());
        assertEquals("Estándar", VehicleCategory.STANDARD.toString());
        assertEquals("Nuevo", VehicleCondition.NEW.toString());
        assertEquals("Mantenimiento", VehicleStatus.MAINTENANCE.toString());
    }
}
