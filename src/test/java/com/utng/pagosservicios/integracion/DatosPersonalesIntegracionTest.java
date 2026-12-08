package com.utng.pagosservicios.integracion;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Datos personales y domicilio: se consultan y editan desde el perfil con la sesion iniciada. */
class DatosPersonalesIntegracionTest extends IntegracionBase {

    private static final String CORREO = "ana@correo.com";
    private static final String CURP_ANA = "LORA000101MDFPDNA1";
    private static final String RFC_ANA = "LORA000101AB3";

    private String token;

    @BeforeEach
    void cliente() {
        // Cliente creado como las cuentas anteriores a V6: sin datos personales.
        token = clienteConCuenta(CORREO, CUENTA, "500.00");
    }

    private ResultActions put(String ruta, String cuerpo) throws Exception {
        return mvc.perform(MockMvcRequestBuilders.put(ruta)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content(cuerpo));
    }

    private ResultActions perfil() throws Exception {
        return mvc.perform(get("/api/v1/perfil").header(HttpHeaders.AUTHORIZATION, "Bearer " + token));
    }

    private static String datosDeAna(String curp, String rfc) {
        return """
                {"nombres":"  Ana  María ","primerApellido":"López","segundoApellido":"Rodríguez",\
                "fechaNacimiento":"2000-01-01","curp":"%s","rfc":"%s","telefono":"(442) 123-4567"}"""
                .formatted(curp, rfc);
    }

    @Test
    void unaCuentaAnteriorApareceIncompletaHastaQueCompletaSusDatos() throws Exception {
        perfil().andExpect(status().isOk())
                .andExpect(jsonPath("$.datosCompletos").value(false))
                .andExpect(jsonPath("$.curp").doesNotExist())
                .andExpect(jsonPath("$.clienteDesde").isNotEmpty());

        put("/api/v1/perfil", datosDeAna(CURP_ANA.toLowerCase(), RFC_ANA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Ana María López Rodríguez"))
                .andExpect(jsonPath("$.nombres").value("Ana María"))
                .andExpect(jsonPath("$.curp").value(CURP_ANA))
                .andExpect(jsonPath("$.rfc").value(RFC_ANA))
                .andExpect(jsonPath("$.telefono").value("4421234567"))
                .andExpect(jsonPath("$.fechaNacimiento").value("2000-01-01"))
                .andExpect(jsonPath("$.datosCompletos").value(false));

        put("/api/v1/perfil/domicilio", """
                {"calle":"Av. Constituyentes","numeroExterior":"45","numeroInterior":"3B","colonia":"El Pocito",\
                "codigoPostal":"76020","municipio":"Querétaro","estado":"queretaro"}""")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.domicilio.estado").value("Querétaro"))
                .andExpect(jsonPath("$.domicilio.numeroInterior").value("3B"))
                .andExpect(jsonPath("$.datosCompletos").value(true));

        // Volver a guardar la misma CURP no choca consigo misma.
        put("/api/v1/perfil", datosDeAna(CURP_ANA, RFC_ANA)).andExpect(status().isOk());
    }

    @Test
    void laCurpDeOtroClienteNoSePuedeUsar() throws Exception {
        mvc.perform(post("/api/v1/auth/registro").contentType(MediaType.APPLICATION_JSON)
                        .content(RegistroIntegracionTest.cuerpo("luis@correo.com", "Secreta123",
                                RegistroIntegracionTest.datosPersonales(RegistroIntegracionTest.CURP_LUIS,
                                        RegistroIntegracionTest.RFC_LUIS, "1995-08-20"), "")))
                .andExpect(status().isCreated());

        put("/api/v1/perfil", RegistroIntegracionTest.datosPersonales(RegistroIntegracionTest.CURP_LUIS,
                "PELL950820ZZ1", "1995-08-20"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("CURP_YA_REGISTRADA"));
    }

    @Test
    void validaLosDatosIgualQueElRegistro() throws Exception {
        put("/api/v1/perfil", datosDeAna("LORA000101MDFPDNA2", RFC_ANA))
                .andExpect(status().is(422))
                .andExpect(jsonPath("$.codigo").value("DATOS_PERSONALES_INVALIDOS"));
        put("/api/v1/perfil", datosDeAna(CURP_ANA, RFC_ANA).replace("López", ""))
                .andExpect(status().isBadRequest());
        put("/api/v1/perfil/domicilio", """
                {"calle":"Av. Constituyentes","numeroExterior":"45","colonia":"El Pocito",\
                "codigoPostal":"7602","municipio":"Querétaro","estado":"Querétaro"}""")
                .andExpect(status().isBadRequest());
        // Nada de lo anterior se guardo.
        perfil().andExpect(jsonPath("$.curp").doesNotExist()).andExpect(jsonPath("$.domicilio").doesNotExist());
    }
}
