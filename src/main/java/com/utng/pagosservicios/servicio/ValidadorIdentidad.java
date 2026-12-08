package com.utng.pagosservicios.servicio;

import com.utng.pagosservicios.dominio.cliente.DatosPersonales;
import com.utng.pagosservicios.dominio.cliente.Domicilio;
import com.utng.pagosservicios.dominio.cliente.EntidadFederativa;
import com.utng.pagosservicios.servicio.excepcion.CodigoError;
import com.utng.pagosservicios.servicio.excepcion.SolicitudInvalidaException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneId;

/**
 * Reglas de identidad que no se pueden expresar con una anotacion: el formato
 * ya lo validaron los DTO, aqui se revisa que los datos sean coherentes entre si.
 * <ul>
 *   <li>Digito verificador de la CURP (algoritmo de RENAPO).</li>
 *   <li>La fecha de nacimiento coincide con la de la CURP, y la del RFC con ambas.</li>
 *   <li>Mayor de edad: solo un adulto puede abrir una cuenta de pagos.</li>
 *   <li>El estado del domicilio es una entidad federativa.</li>
 * </ul>
 */
@Component
public class ValidadorIdentidad {

    static final int EDAD_MINIMA = 18;
    static final int EDAD_MAXIMA = 120;

    /** Valor de cada caracter para el digito verificador de la CURP. */
    private static final String DICCIONARIO_CURP = "0123456789ABCDEFGHIJKLMNÑOPQRSTUVWXYZ";

    private final Clock reloj;
    private final ZoneId zona;

    public ValidadorIdentidad(Clock reloj, @Value("${pagos.zona-horaria:America/Mexico_City}") ZoneId zona) {
        this.reloj = reloj;
        this.zona = zona;
    }

    public void validar(DatosPersonales datos) {
        if (!digitoVerificadorValido(datos.curp())) {
            throw invalido("La CURP no es válida: revisa que esté bien escrita (el último dígito no corresponde).");
        }
        LocalDate segunCurp = fechaDeCurp(datos.curp());
        if (segunCurp == null || !segunCurp.equals(datos.fechaNacimiento())) {
            throw invalido("La fecha de nacimiento no coincide con la de tu CURP.");
        }
        // CURP y RFC comparten AAMMDD (posiciones 5 a 10).
        if (!datos.rfc().substring(4, 10).equals(datos.curp().substring(4, 10))) {
            throw invalido("La fecha de tu RFC no coincide con la de tu CURP.");
        }
        LocalDate hoy = LocalDate.now(reloj.withZone(zona));
        if (datos.fechaNacimiento().isAfter(hoy)) {
            throw invalido("La fecha de nacimiento no puede ser futura.");
        }
        int edad = Period.between(datos.fechaNacimiento(), hoy).getYears();
        if (edad < EDAD_MINIMA) {
            throw invalido("Debes ser mayor de edad (18 años) para abrir una cuenta.");
        }
        if (edad > EDAD_MAXIMA) {
            throw invalido("Revisa tu fecha de nacimiento.");
        }
    }

    /** Devuelve el domicilio con el nombre oficial del estado. */
    public Domicilio validar(Domicilio domicilio) {
        EntidadFederativa estado = EntidadFederativa.buscar(domicilio.getEstado())
                .orElseThrow(() -> invalido("El estado del domicilio no es una entidad federativa de México."));
        return new Domicilio(domicilio.getCalle(), domicilio.getNumeroExterior(), domicilio.getNumeroInterior(),
                domicilio.getColonia(), domicilio.getCodigoPostal(), domicilio.getMunicipio(), estado.getNombre());
    }

    /**
     * Digito 18 de la CURP: suma de cada uno de los 17 caracteres anteriores por
     * su peso (18 - posicion); el digito es (10 - suma mod 10) mod 10.
     */
    static boolean digitoVerificadorValido(String curp) {
        if (curp == null || curp.length() != 18 || !Character.isDigit(curp.charAt(17))) {
            return false;
        }
        int suma = 0;
        for (int i = 0; i < 17; i++) {
            int valor = DICCIONARIO_CURP.indexOf(curp.charAt(i));
            if (valor < 0) {
                return false;
            }
            suma += valor * (18 - i);
        }
        int digito = (10 - suma % 10) % 10;
        return digito == curp.charAt(17) - '0';
    }

    /**
     * Fecha de nacimiento escrita en la CURP (AAMMDD). El caracter 17 indica el
     * siglo: un digito para nacidos antes del 2000 y una letra del 2000 en adelante.
     */
    static LocalDate fechaDeCurp(String curp) {
        try {
            int anio = Integer.parseInt(curp.substring(4, 6));
            int mes = Integer.parseInt(curp.substring(6, 8));
            int dia = Integer.parseInt(curp.substring(8, 10));
            int siglo = Character.isDigit(curp.charAt(16)) ? 1900 : 2000;
            return LocalDate.of(siglo + anio, mes, dia);
        } catch (NumberFormatException | DateTimeException | IndexOutOfBoundsException e) {
            return null;
        }
    }

    private static SolicitudInvalidaException invalido(String mensaje) {
        return new SolicitudInvalidaException(CodigoError.DATOS_PERSONALES_INVALIDOS, mensaje);
    }
}
