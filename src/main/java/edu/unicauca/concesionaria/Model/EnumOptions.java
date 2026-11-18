package edu.unicauca.concesionaria.Model;

import java.util.Locale;

/**
 * Conversión centralizada entre enums y los valores que se guardan en BD.
 * El valor persistido es el nombre del enum en minúsculas.
 */
public final class EnumOptions {

    private EnumOptions() {
    }

    public static <E extends Enum<E>> E opFromValue(Class<E> prmType, String prmValue) {
        if (prmType == null || prmValue == null) {
            return null;
        }
        try {
            return Enum.valueOf(prmType, prmValue.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    public static <E extends Enum<E>> String opDisplay(Class<E> prmType, String prmValue) {
        E varOption = opFromValue(prmType, prmValue);
        if (varOption != null) {
            return varOption.toString();
        }
        return prmValue == null ? "" : prmValue;
    }

    public static <E extends Enum<E>> String opValue(E prmOption) {
        return prmOption == null ? null : prmOption.name().toLowerCase(Locale.ROOT);
    }
}
