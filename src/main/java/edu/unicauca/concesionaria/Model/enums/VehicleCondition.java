package edu.unicauca.concesionaria.Model.enums;

public enum VehicleCondition {
    NEW,
    USED;

    @Override
    public String toString() {
        return switch (this) {
            case NEW -> "Nuevo";
            case USED -> "Usado";
        };
    }
}
