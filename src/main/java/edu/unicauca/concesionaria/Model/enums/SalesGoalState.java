package edu.unicauca.concesionaria.Model.enums;

public enum SalesGoalState {
    ACTIVE,
    INACTIVE,
    COMPLETE;

    @Override
    public String toString() {
        return switch (this) {
            case ACTIVE -> "Activa";
            case INACTIVE -> "Inactiva";
            case COMPLETE -> "Completada";
        };
    }
}
