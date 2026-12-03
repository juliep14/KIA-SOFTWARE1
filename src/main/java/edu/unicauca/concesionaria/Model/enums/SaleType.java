package edu.unicauca.concesionaria.Model.enums;

public enum SaleType {
    CASH,
    FINANCING;

    @Override
    public String toString() {
        return switch (this) {
            case CASH -> "Contado";
            case FINANCING -> "Financiación";
        };
    }
}