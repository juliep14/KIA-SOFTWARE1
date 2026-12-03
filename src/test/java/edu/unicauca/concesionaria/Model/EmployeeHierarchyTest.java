package edu.unicauca.concesionaria.Model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EmployeeHierarchyTest {

    @Test
    @DisplayName("clsManager debe exponer los permisos completos de un gerente")
    void testManagerPermissions() {
        clsManager manager = new clsManager();
        manager.setAttRole(clsEmployee.ROLE_MANAGER);

        assertTrue(manager.opIsManager());
        assertEquals("Gerente", manager.opGetRoleDisplayName());
        assertTrue(manager.opHasPermission(EmployeePermission.MANAGE_EMPLOYEES));
        assertTrue(manager.opHasPermission(EmployeePermission.MANAGE_SALES_GOALS));
        assertTrue(manager.opHasPermission(EmployeePermission.MANAGE_CUSTOMERS));
        assertTrue(manager.opHasPermission(EmployeePermission.MANAGE_INVENTORY));
        assertTrue(manager.opHasPermission(EmployeePermission.REGISTER_SALES));
        assertTrue(manager.opHasPermission(EmployeePermission.VIEW_REPORTS));
    }

    @Test
    @DisplayName("clsSeller debe exponer únicamente los permisos de un vendedor")
    void testSellerPermissions() {
        clsSeller seller = new clsSeller();
        seller.setAttRole(clsEmployee.ROLE_SELLER);

        assertTrue(seller.opIsSeller());
        assertEquals("Vendedor", seller.opGetRoleDisplayName());
        assertTrue(seller.opHasPermission(EmployeePermission.MANAGE_CUSTOMERS));
        assertTrue(seller.opHasPermission(EmployeePermission.REGISTER_SALES));
        assertTrue(seller.opHasPermission(EmployeePermission.VIEW_REPORTS));
        assertFalse(seller.opHasPermission(EmployeePermission.MANAGE_EMPLOYEES));
        assertFalse(seller.opHasPermission(EmployeePermission.MANAGE_SALES_GOALS));
        assertFalse(seller.opHasPermission(EmployeePermission.MANAGE_INVENTORY));
    }

    @Test
    @DisplayName("La fábrica debe crear la subclase correcta según el rol")
    void testCreateByRole() {
        assertInstanceOf(clsManager.class, clsEmployee.opCreateByRole("manager"));
        assertInstanceOf(clsManager.class, clsEmployee.opCreateByRole(" MANAGER "));
        assertInstanceOf(clsSeller.class, clsEmployee.opCreateByRole("seller"));
        assertInstanceOf(clsSeller.class, clsEmployee.opCreateByRole("Seller"));
        assertInstanceOf(clsEmployee.class, clsEmployee.opCreateByRole("desconocido"));
        assertInstanceOf(clsEmployee.class, clsEmployee.opCreateByRole(null));
    }

    @Test
    @DisplayName("El empleado base no debe conceder permisos")
    void testBaseEmployeeHasNoPermissions() {
        clsEmployee employee = new clsEmployee();
        employee.setAttRole("otro");

        assertTrue(employee.opGetPermissions().isEmpty());
        assertEquals("Sin permisos", employee.opGetPermissionsSummary());
        assertFalse(employee.opHasPermission(EmployeePermission.MANAGE_EMPLOYEES));
        assertEquals("otro", employee.opGetRoleDisplayName());
    }

    @Test
    @DisplayName("El resumen de permisos debe describir los permisos del rol")
    void testPermissionsSummary() {
        clsManager manager = new clsManager();
        assertTrue(manager.opGetPermissionsSummary().contains("Gestionar empleados"));

        clsSeller seller = new clsSeller();
        assertFalse(seller.opGetPermissionsSummary().contains("Gestionar empleados"));
        assertTrue(seller.opGetPermissionsSummary().contains("Gestionar clientes"));
    }
}
