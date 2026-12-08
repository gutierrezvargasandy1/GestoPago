package com.utng.pagosservicios.dominio.cliente;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;

/** Las 32 entidades federativas de Mexico, para el domicilio del cliente. */
public enum EntidadFederativa {

    AGUASCALIENTES("Aguascalientes"),
    BAJA_CALIFORNIA("Baja California"),
    BAJA_CALIFORNIA_SUR("Baja California Sur"),
    CAMPECHE("Campeche"),
    CHIAPAS("Chiapas"),
    CHIHUAHUA("Chihuahua"),
    CIUDAD_DE_MEXICO("Ciudad de México"),
    COAHUILA("Coahuila"),
    COLIMA("Colima"),
    DURANGO("Durango"),
    ESTADO_DE_MEXICO("Estado de México"),
    GUANAJUATO("Guanajuato"),
    GUERRERO("Guerrero"),
    HIDALGO("Hidalgo"),
    JALISCO("Jalisco"),
    MICHOACAN("Michoacán"),
    MORELOS("Morelos"),
    NAYARIT("Nayarit"),
    NUEVO_LEON("Nuevo León"),
    OAXACA("Oaxaca"),
    PUEBLA("Puebla"),
    QUERETARO("Querétaro"),
    QUINTANA_ROO("Quintana Roo"),
    SAN_LUIS_POTOSI("San Luis Potosí"),
    SINALOA("Sinaloa"),
    SONORA("Sonora"),
    TABASCO("Tabasco"),
    TAMAULIPAS("Tamaulipas"),
    TLAXCALA("Tlaxcala"),
    VERACRUZ("Veracruz"),
    YUCATAN("Yucatán"),
    ZACATECAS("Zacatecas");

    private final String nombre;

    EntidadFederativa(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }

    /** Busca por nombre sin importar mayusculas ni acentos ("queretaro" -> Querétaro). */
    public static Optional<EntidadFederativa> buscar(String texto) {
        if (texto == null || texto.isBlank()) {
            return Optional.empty();
        }
        String buscado = simplificar(texto);
        return Arrays.stream(values())
                .filter(e -> simplificar(e.nombre).equals(buscado) || e.name().equals(buscado.replace(' ', '_')))
                .findFirst();
    }

    private static String simplificar(String texto) {
        return Normalizer.normalize(texto.strip(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .replaceAll("\\s+", " ")
                .toUpperCase(Locale.ROOT);
    }
}
