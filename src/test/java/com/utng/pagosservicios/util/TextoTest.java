package com.utng.pagosservicios.util;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class TextoTest {

    @Test
    void limpiaEspaciosYVuelveNullLoOpcionalVacio() {
        assertThat(Texto.limpiar("  Ana   María ")).isEqualTo("Ana María");
        assertThat(Texto.opcional("   ")).isNull();
        assertThat(Texto.opcional(null)).isNull();
    }

    @Test
    void lasClavesVanEnMayusculasYSinEspacios() {
        assertThat(Texto.clave(" pell 950820-hgtrss03 ")).isEqualTo("PELL950820HGTRSS03");
    }

    @Test
    void elTelefonoQuedaEnDiezDigitos() {
        assertThat(Texto.telefono("+52 (418) 123-4567")).isEqualTo("4181234567");
        assertThat(Texto.telefono("52 418 123 4567")).isEqualTo("4181234567");
        assertThat(Texto.telefono("+521 418 123 4567")).isEqualTo("4181234567");
        assertThat(Texto.telefono("418.123.4567")).isEqualTo("4181234567");
        // Lo que no es un telefono se deja para que la validacion lo rechace.
        assertThat(Texto.telefono("12345678")).isEqualTo("12345678");
    }
}
