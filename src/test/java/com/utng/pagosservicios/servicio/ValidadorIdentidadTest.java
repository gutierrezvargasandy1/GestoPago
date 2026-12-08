package com.utng.pagosservicios.servicio;

import com.utng.pagosservicios.dominio.cliente.DatosPersonales;
import com.utng.pagosservicios.dominio.cliente.Domicilio;
import com.utng.pagosservicios.dominio.cliente.EntidadFederativa;
import com.utng.pagosservicios.servicio.excepcion.CodigoError;
import com.utng.pagosservicios.servicio.excepcion.SolicitudInvalidaException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ValidadorIdentidadTest {

    /** 7 de diciembre de 2026 a mediodia en Mexico. */
    private final ValidadorIdentidad validador = new ValidadorIdentidad(
            Clock.fixed(Instant.parse("2026-12-07T18:00:00Z"), ZoneOffset.UTC), ZoneId.of("America/Mexico_City"));

    private static DatosPersonales datos(String curp, String rfc, LocalDate nacimiento) {
        return new DatosPersonales("Luis", "Pérez", "Ledesma", nacimiento, curp, rfc, "4181234567");
    }

    /** CURP publicas de ejemplo (formato y digito verificador correctos). */
    @ParameterizedTest
    @ValueSource(strings = {"HEGG560427MVZRRL04", "MAHJ280603MSPRRV09", "PELL950820HGTRSS03", "LORA000101MDFPDNA1"})
    void reconoceElDigitoVerificadorCorrecto(String curp) {
        assertThat(ValidadorIdentidad.digitoVerificadorValido(curp)).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {"HEGG560427MVZRRL05", "PELL950820HGTRSS00", "PELL950820HGTRSS0", "PELL950820HGTRSS0X"})
    void rechazaUnDigitoVerificadorIncorrecto(String curp) {
        assertThat(ValidadorIdentidad.digitoVerificadorValido(curp)).isFalse();
    }

    @Test
    void elSigloDeLaFechaDependeDeLaHomoclave() {
        assertThat(ValidadorIdentidad.fechaDeCurp("PELL950820HGTRSS03")).isEqualTo(LocalDate.of(1995, 8, 20));
        assertThat(ValidadorIdentidad.fechaDeCurp("LORA000101MDFPDNA1")).isEqualTo(LocalDate.of(2000, 1, 1));
        assertThat(ValidadorIdentidad.fechaDeCurp("PELL953020HGTRSS03")).isNull();
    }

    @Test
    void aceptaDatosCoherentes() {
        validador.validar(datos("PELL950820HGTRSS03", "PELL950820AB1", LocalDate.of(1995, 8, 20)));
    }

    @Test
    void laFechaDeNacimientoDebeSerLaDeLaCurp() {
        assertThatThrownBy(() -> validador.validar(datos("PELL950820HGTRSS03", "PELL950820AB1", LocalDate.of(1995, 8, 21))))
                .isInstanceOf(SolicitudInvalidaException.class)
                .hasMessageContaining("CURP")
                .extracting("codigo").isEqualTo(CodigoError.DATOS_PERSONALES_INVALIDOS);
    }

    @Test
    void laFechaDelRfcDebeSerLaDeLaCurp() {
        assertThatThrownBy(() -> validador.validar(datos("PELL950820HGTRSS03", "PELL950821AB1", LocalDate.of(1995, 8, 20))))
                .hasMessageContaining("RFC");
    }

    @Test
    void soloMayoresDeEdad() {
        // Cumple 18 el 8 de diciembre de 2026: un dia antes todavia es menor.
        String curp = conDigito("PELL081208HGTRSSA");
        assertThatThrownBy(() -> validador.validar(datos(curp, "PELL081208AB1", LocalDate.of(2008, 12, 8))))
                .hasMessageContaining("mayor de edad");
        // Cumplio 18 el 7 de diciembre de 2026 (hoy).
        String hoy = conDigito("PELL081207HGTRSSA");
        validador.validar(datos(hoy, "PELL081207AB1", LocalDate.of(2008, 12, 7)));
    }

    @Test
    void elEstadoSeGuardaConSuNombreOficial() {
        Domicilio d = validador.validar(new Domicilio("Hidalgo", "1", null, "Centro", "37800", "Dolores Hidalgo",
                "  guanajuato "));
        assertThat(d.getEstado()).isEqualTo("Guanajuato");
        assertThat(EntidadFederativa.buscar("ciudad de mexico")).contains(EntidadFederativa.CIUDAD_DE_MEXICO);
        assertThat(EntidadFederativa.buscar("Nuevo Leon")).contains(EntidadFederativa.NUEVO_LEON);
        assertThatThrownBy(() -> validador.validar(new Domicilio("A", "1", null, "B", "37800", "C", "Texas")))
                .isInstanceOf(SolicitudInvalidaException.class);
    }

    @Test
    void elNombreCompletoUneNombresYApellidos() {
        assertThat(new DatosPersonales("Ana", "López", null, null, null, null, null).nombreCompleto())
                .isEqualTo("Ana López");
        assertThat(datos("PELL950820HGTRSS03", "PELL950820AB1", null).toString())
                .doesNotContain("PELL950820HGTRSS03").doesNotContain("4181234567");
    }

    /** Agrega el digito verificador correcto a los primeros 17 caracteres. */
    private static String conDigito(String primeros17) {
        for (char d = '0'; d <= '9'; d++) {
            if (ValidadorIdentidad.digitoVerificadorValido(primeros17 + d)) {
                return primeros17 + d;
            }
        }
        throw new IllegalArgumentException(primeros17);
    }
}
