package edu.unicauca.concesionaria.Model.enums;

public enum VehicleStatus {
    AVAILABLE,
    RESERVED,
    SOLD,
    MAINTENANCE;

    @Override
    public String toString() {
        return switch (this) {
            case AVAILABLE -> "Disponible";
            case RESERVED -> "Reservado";
            case SOLD -> "Vendido";
            case MAINTENANCE -> "Mantenimiento";
        };
    }
}
