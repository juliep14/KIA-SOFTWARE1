package edu.unicauca.concesionaria.Model;

/**
 * Permisos funcionales que diferencian a un Gerente de un Vendedor.
 */
public enum EmployeePermission {

    MANAGE_EMPLOYEES("Gestionar empleados"),
    MANAGE_SALES_GOALS("Gestionar metas de ventas"),
    MANAGE_CUSTOMERS("Gestionar clientes"),
    MANAGE_INVENTORY("Gestionar inventario de unidades"),
    REGISTER_SALES("Registrar ventas"),
    VIEW_REPORTS("Consultar reportes");

    private final String attDescription;

    EmployeePermission(String prmDescription) {
        this.attDescription = prmDescription;
    }

    public String getAttDescription() {
        return attDescription;
    }
}
