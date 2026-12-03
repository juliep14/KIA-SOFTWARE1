package edu.unicauca.concesionaria.Model.enums;

public enum EmployeeRole {
    MANAGER,
    SELLER;

    @Override
    public String toString() {
        return switch (this) {
            case MANAGER -> "Gerente";
            case SELLER -> "Vendedor";
        };
    }
}
