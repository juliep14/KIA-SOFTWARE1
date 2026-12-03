package edu.unicauca.concesionaria.Model;

import java.util.EnumSet;
import java.util.Set;

/**
 * Gerente de la concesionaria. Tiene control total sobre empleados, metas,
 * clientes, inventario y reportes.
 */
public class clsManager extends clsEmployee {

    @Override
    public Set<EmployeePermission> opGetPermissions() {
        return EnumSet.of(
                EmployeePermission.MANAGE_EMPLOYEES,
                EmployeePermission.MANAGE_SALES_GOALS,
                EmployeePermission.MANAGE_CUSTOMERS,
                EmployeePermission.MANAGE_INVENTORY,
                EmployeePermission.REGISTER_SALES,
                EmployeePermission.VIEW_REPORTS);
    }

    @Override
    public String opGetRoleDisplayName() {
        return "Gerente";
    }
}
