package edu.unicauca.concesionaria.Model;

import edu.unicauca.concesionaria.Model.enums.EmployeeRole;
import lombok.Data;

import java.util.Date;
import java.util.EnumSet;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Empleado base de la concesionaria. Las especializaciones {@link clsManager}
 * (Gerente) y {@link clsSeller} (Vendedor) definen sus propios permisos.
 */
@Data
public class clsEmployee {

    public static final String ROLE_MANAGER = "manager";
    public static final String ROLE_SELLER = "seller";

    private int attEmployeeId;
    private String attName;
    private String attPhone;
    private double attSalary;
    private Date attHireDate;
    private String attRole;
    private String attState;

    /**
     * Permisos del empleado. La clase base no concede permisos; las subclases
     * los sobrescriben según su rol.
     */
    public Set<EmployeePermission> opGetPermissions() {
        return EnumSet.noneOf(EmployeePermission.class);
    }

    public boolean opHasPermission(EmployeePermission prmPermission) {
        return prmPermission != null && opGetPermissions().contains(prmPermission);
    }

    public boolean opIsManager() {
        return EnumOptions.opFromValue(EmployeeRole.class, attRole) == EmployeeRole.MANAGER;
    }

    public boolean opIsSeller() {
        return EnumOptions.opFromValue(EmployeeRole.class, attRole) == EmployeeRole.SELLER;
    }

    public String opGetRoleDisplayName() {
        EmployeeRole varRole = EnumOptions.opFromValue(EmployeeRole.class, attRole);
        if (varRole != null) {
            return varRole.toString();
        }
        return attRole == null || attRole.isBlank() ? "Sin rol" : attRole;
    }

    public String opGetPermissionsSummary() {
        Set<EmployeePermission> varPermissions = opGetPermissions();
        if (varPermissions.isEmpty()) {
            return "Sin permisos";
        }
        return varPermissions.stream()
                .map(EmployeePermission::getAttDescription)
                .sorted()
                .collect(Collectors.joining(", "));
    }

    /**
     * Crea la especialización correcta a partir del rol almacenado en base de datos.
     * Si el rol no es reconocido se devuelve un empleado base para no romper la carga.
     */
    public static clsEmployee opCreateByRole(String prmRole) {
        EmployeeRole varRole = EnumOptions.opFromValue(EmployeeRole.class, prmRole);
        if (varRole == EmployeeRole.MANAGER) {
            return new clsManager();
        }
        if (varRole == EmployeeRole.SELLER) {
            return new clsSeller();
        }
        return new clsEmployee();
    }
}
