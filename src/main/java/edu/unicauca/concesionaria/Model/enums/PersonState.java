package edu.unicauca.concesionaria.Model.enums;

public enum PersonState {
    ACTIVE,
    INACTIVE;

    @Override
    public String toString() {
        return switch (this) {
            case ACTIVE -> "Activo";
            case INACTIVE -> "Inactivo";
        };
    }
}
