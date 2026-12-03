package edu.unicauca.concesionaria.Model;

import java.util.EnumSet;
import java.util.Set;

/**
 * Vendedor de la concesionaria. Puede gestionar clientes, registrar ventas y
 * consultar reportes, pero no administrar empleados, metas ni inventario.
 */
public class clsSeller extends clsEmployee {

    @Override
    public Set<EmployeePermission> opGetPermissions() {
        return EnumSet.of(
                EmployeePermission.MANAGE_CUSTOMERS,
                EmployeePermission.REGISTER_SALES,
                EmployeePermission.VIEW_REPORTS);
    }

    @Override
    public String opGetRoleDisplayName() {
        return "Vendedor";
    }
}
