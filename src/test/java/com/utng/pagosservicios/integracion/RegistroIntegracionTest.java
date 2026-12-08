package com.utng.pagosservicios.integracion;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class RegistroIntegracionTest extends IntegracionBase {

    /** CURP real en formato y digito verificador (persona ficticia), RFC con la misma fecha. */
    static final String CURP_LUIS = "PELL950820HGTRSS03";
    static final String RFC_LUIS = "PELL950820AB1";

    private ResultActions registrar(String cuerpo) throws Exception {
        return mvc.perform(post("/api/v1/auth/registro").contentType(MediaType.APPLICATION_JSON).content(cuerpo));
    }

    static String datosPersonales(String curp, String rfc, String fechaNacimiento) {
        return """
                {"nombres":"Luis","primerApellido":"Pérez","segundoApellido":"Ledesma",\
                "fechaNacimiento":"%s","curp":"%s","rfc":"%s","telefono":"+52 418 123 4567"}"""
                .formatted(fechaNacimiento, curp, rfc);
    }

    static String domicilio() {
        return """
                {"calle":"Av. Hidalgo","numeroExterior":"120","numeroInterior":"","colonia":"Centro",\
                "codigoPostal":"37800","municipio":"Dolores Hidalgo","estado":"guanajuato"}""";
    }

    static String cuerpo(String correo, String password, String datosPersonales, String extra) {
        return """
                {"correo":"%s","password":"%s","datosPersonales":%s,"domicilio":%s,"aceptaTerminos":true%s}"""
                .formatted(correo, password, datosPersonales, domicilio(), extra);
    }

    private static String cuerpo(String correo, String password) {
        return cuerpo(correo, password, datosPersonales(CURP_LUIS, RFC_LUIS, "1995-08-20"), "");
    }

    @Test
    void registraAlClienteConSusDatosYPuedeIniciarSesion() throws Exception {
        registrar(cuerpo("Luis.Perez@Correo.com", "Secreta123"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.usuario").value("luis.perez@correo.com"))
                .andExpect(jsonPath("$.nombre").value("Luis Pérez Ledesma"))
                .andExpect(jsonPath("$.numeroCuenta", matchesPattern("^[1-9][0-9]{9}$")))
                .andExpect(content().string(not(containsString("Secreta123"))))
                .andExpect(content().string(not(containsString("password"))));

        mvc.perform(post("/api/v1/auth/token").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"LUIS.PEREZ@correo.com\",\"password\":\"Secreta123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.desafio").isNotEmpty())
                .andExpect(jsonPath("$.requiereConfiguracion").value(true));
    }

    @Test
    void unCorreoRepetidoEs409() throws Exception {
        registrar(cuerpo("luis.perez@correo.com", "Secreta123")).andExpect(status().isCreated());

        registrar(cuerpo("LUIS.PEREZ@correo.com", "OtraClave456",
                datosPersonales("LOAR000101MDFPLNA7", "LOAR000101XY2", "2000-01-01"), ""))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("USUARIO_YA_REGISTRADO"));
    }

    @Test
    void unaCurpOUnRfcYaRegistradosSon409() throws Exception {
        registrar(cuerpo("luis.perez@correo.com", "Secreta123")).andExpect(status().isCreated());

        // Misma CURP (escrita en minusculas y con espacios: se normaliza).
        registrar(cuerpo("otro@correo.com", "Secreta123",
                datosPersonales(" pell950820hgtrss03 ", "PELL950820XX9", "1995-08-20"), ""))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("CURP_YA_REGISTRADA"));

        // Otra CURP valida con la misma fecha, pero el RFC ya es de Luis.
        registrar(cuerpo("otro@correo.com", "Secreta123",
                datosPersonales("PELL950820HGTRSN01", RFC_LUIS, "1995-08-20"), ""))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("RFC_YA_REGISTRADO"));
    }

    @Test
    void validaQueCurpRfcYFechaSeanCoherentes() throws Exception {
        // Digito verificador incorrecto (el correcto es 3).
        registrar(cuerpo("a@correo.com", "Secreta123", datosPersonales("PELL950820HGTRSS04", RFC_LUIS, "1995-08-20"), ""))
                .andExpect(status().is(422))
                .andExpect(jsonPath("$.codigo").value("DATOS_PERSONALES_INVALIDOS"));
        // La fecha de nacimiento no es la de la CURP.
        registrar(cuerpo("a@correo.com", "Secreta123", datosPersonales(CURP_LUIS, RFC_LUIS, "1995-08-21"), ""))
                .andExpect(status().is(422));
        // La fecha del RFC no es la de la CURP.
        registrar(cuerpo("a@correo.com", "Secreta123", datosPersonales(CURP_LUIS, "PELL950821AB1", "1995-08-20"), ""))
                .andExpect(status().is(422));
        // Menor de edad (nacido en 2012).
        registrar(cuerpo("a@correo.com", "Secreta123",
                datosPersonales("GOMA120315HGTNRNA3", "GOMA120315AB1", "2012-03-15"), ""))
                .andExpect(status().is(422))
                .andExpect(jsonPath("$.detail", containsString("mayor de edad")));
    }

    @Test
    void rechazaFormatosInvalidos() throws Exception {
        registrar(cuerpo("luis.perez@correo.com", "corta1")).andExpect(status().isBadRequest());
        registrar(cuerpo("luis.perez@correo.com", "soloLetrasSinNumero")).andExpect(status().isBadRequest());
        registrar(cuerpo("luis.perez", "Secreta123")).andExpect(status().isBadRequest());
        registrar(cuerpo("luis perez@correo", "Secreta123")).andExpect(status().isBadRequest());
        // CURP corta, RFC de persona moral (12 caracteres), telefono de 8 digitos.
        registrar(cuerpo("a@correo.com", "Secreta123", datosPersonales("PELL950820HGT", RFC_LUIS, "1995-08-20"), ""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores[0].campo").value("datosPersonales.curp"));
        registrar(cuerpo("a@correo.com", "Secreta123", datosPersonales(CURP_LUIS, "PEL950820AB1", "1995-08-20"), ""))
                .andExpect(status().isBadRequest());
        registrar(cuerpo("a@correo.com", "Secreta123",
                datosPersonales(CURP_LUIS, RFC_LUIS, "1995-08-20").replace("+52 418 123 4567", "12345678"), ""))
                .andExpect(status().isBadRequest());
        // Sin domicilio.
        registrar("""
                {"correo":"a@correo.com","password":"Secreta123","datosPersonales":%s,"aceptaTerminos":true}"""
                .formatted(datosPersonales(CURP_LUIS, RFC_LUIS, "1995-08-20")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void elEstadoDebeSerUnaEntidadFederativa() throws Exception {
        registrar(cuerpo("a@correo.com", "Secreta123", datosPersonales(CURP_LUIS, RFC_LUIS, "1995-08-20"), "")
                .replace("\"guanajuato\"", "\"Texas\""))
                .andExpect(status().is(422));
    }

    @Test
    void sinAceptarLosTerminosNoSeCreaLaCuenta() throws Exception {
        registrar(cuerpo("luis.perez@correo.com", "Secreta123").replace("\"aceptaTerminos\":true", "\"aceptaTerminos\":false"))
                .andExpect(status().isBadRequest());
        registrar(cuerpo("luis.perez@correo.com", "Secreta123").replace(",\"aceptaTerminos\":true", ""))
                .andExpect(status().isBadRequest());
    }

    @Test
    void losTerminosSonPublicos() throws Exception {
        mvc.perform(get("/api/v1/terminos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.version").value("1.1"))
                .andExpect(jsonPath("$.secciones[0].titulo").isNotEmpty());
    }

    /** El cliente no puede darse saldo ni permisos: un campo que no se espera es 400. */
    @Test
    void noAceptaCamposQueDecideElServidor() throws Exception {
        registrar(cuerpo("luis.perez@correo.com", "Secreta123",
                datosPersonales(CURP_LUIS, RFC_LUIS, "1995-08-20"), ",\"saldo\":1000000"))
                .andExpect(status().isBadRequest());
    }
}
