package edu.unicauca.concesionaria.Model.enums;

public enum VehicleCategory {
    STANDARD,
    LUXURY;

    @Override
    public String toString() {
        return switch (this) {
            case STANDARD -> "Estándar";
            case LUXURY -> "Lujo";
        };
    }
}
