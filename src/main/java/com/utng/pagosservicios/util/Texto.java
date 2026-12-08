package com.utng.pagosservicios.util;

import java.util.Locale;

/**
 * Normaliza lo que el cliente escribe en formularios antes de validarlo, para que
 * " gUVA 040512... " y "GUVA040512..." sean el mismo dato.
 */
public final class Texto {

    private Texto() {
    }

    /** Sin espacios al inicio ni al final y con un solo espacio entre palabras. */
    public static String limpiar(String valor) {
        return valor == null ? null : valor.strip().replaceAll("\\s+", " ");
    }

    /** Como {@link #limpiar}, pero un texto vacio se vuelve null (campos opcionales). */
    public static String opcional(String valor) {
        String limpio = limpiar(valor);
        return limpio == null || limpio.isEmpty() ? null : limpio;
    }

    /** Claves como CURP y RFC: en mayusculas y sin espacios ni guiones. */
    public static String clave(String valor) {
        return valor == null ? null : valor.replaceAll("[\\s-]", "").toUpperCase(Locale.ROOT);
    }

    /**
     * Telefono de 10 digitos: quita espacios, guiones, parentesis y puntos, y la
     * lada de pais (+52, o +521 del formato anterior para celulares).
     */
    public static String telefono(String valor) {
        if (valor == null) {
            return null;
        }
        String telefono = valor.replaceAll("[\\s().-]", "");
        if (telefono.startsWith("+")) {
            telefono = telefono.substring(1);
        }
        if (telefono.length() == 12 && telefono.startsWith("52")) {
            telefono = telefono.substring(2);
        } else if (telefono.length() == 13 && telefono.startsWith("521")) {
            telefono = telefono.substring(3);
        }
        return telefono;
    }
}
