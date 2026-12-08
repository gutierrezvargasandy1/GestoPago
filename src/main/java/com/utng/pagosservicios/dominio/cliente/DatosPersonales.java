package com.utng.pagosservicios.dominio.cliente;

import com.utng.pagosservicios.util.Enmascarar;

import java.time.LocalDate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Identificacion y contacto del cliente. Los valores llegan ya normalizados
 * (CURP y RFC en mayusculas, telefono de 10 digitos); el segundo apellido es
 * opcional.
 */
public record DatosPersonales(String nombres, String primerApellido, String segundoApellido,
                              LocalDate fechaNacimiento, String curp, String rfc, String telefono) {

    /** "José Andrés Gutiérrez Vargas": el nombre que se muestra en la app. */
    public String nombreCompleto() {
        return Stream.of(nombres, primerApellido, segundoApellido)
                .filter(parte -> parte != null && !parte.isBlank())
                .collect(Collectors.joining(" "));
    }

    /** CURP, RFC y telefono son datos personales: en un log solo se ven enmascarados. */
    @Override
    public String toString() {
        return "DatosPersonales[nombres=" + nombres + ", curp=" + Enmascarar.ultimos(curp)
                + ", rfc=" + Enmascarar.ultimos(rfc) + ", telefono=" + Enmascarar.ultimos(telefono) + "]";
    }
}
