package edu.unicauca.concesionaria.Model.enums;

public enum VehicleFuelType {
    ELECTRIC,
    GASOLINE,
    HYBRID;

    @Override
    public String toString() {
        return switch (this) {
            case ELECTRIC -> "Eléctrico";
            case GASOLINE -> "Gasolina";
            case HYBRID -> "Híbrido";
        };
    }
}
