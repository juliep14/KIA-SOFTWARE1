package edu.unicauca.concesionaria.Model.enums;

public enum SaleStatus {
    CONFIRMED,
    CANCELLED,
    INPROGRESS;

    @Override
    public String toString() {
        return switch (this) {
            case CONFIRMED -> "Confirmada";
            case CANCELLED -> "Cancelada";
            case INPROGRESS -> "En progreso";
        };
    }
}