package edu.unicauca.concesionaria.Model.enums;

public enum SalesGoalType {
    MONTHLY,
    QUARTERLY,
    YEARLY;

    @Override
    public String toString() {
        return switch (this) {
            case MONTHLY -> "Mensual";
            case QUARTERLY -> "Trimestral";
            case YEARLY -> "Anual";
        };
    }
}
