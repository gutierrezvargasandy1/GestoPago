package com.utng.pagosservicios.web.dto;

/** Expresiones regulares de los datos de identidad que se piden en Mexico. */
public final class FormatosMexico {

    /** Letras (con acentos y ñ), espacios, puntos, guiones y apostrofos: "Ma. de la Luz", "O'Brien". */
    public static final String NOMBRE = "^\\p{L}[\\p{L}\\p{M} .'-]*$";

    /**
     * CURP (formato de RENAPO): 4 letras, fecha AAMMDD, sexo (H, M o X), entidad de
     * nacimiento, 3 consonantes internas, homoclave y digito verificador.
     */
    public static final String CURP = "^[A-Z][AEIOUX][A-Z]{2}\\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\\d|3[01])[HMX]"
            + "(AS|BC|BS|CC|CL|CM|CS|CH|DF|DG|GT|GR|HG|JC|MC|MN|MS|NT|NL|OC|PL|QT|QR|SP|SL|SR|TC|TS|TL|VZ|YN|ZS|NE)"
            + "[B-DF-HJ-NP-TV-Z]{3}[A-Z\\d]\\d$";

    /** RFC de persona fisica: 4 letras, fecha AAMMDD y homoclave de 3 caracteres. */
    public static final String RFC = "^[A-ZÑ&]{4}\\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\\d|3[01])[A-Z\\d]{2}[A\\d]$";

    /** 10 digitos; en Mexico ningun numero empieza con 0 o 1. */
    public static final String TELEFONO = "^[2-9]\\d{9}$";

    /** 5 digitos, de 01000 a 99999. */
    public static final String CODIGO_POSTAL = "^(0[1-9]|[1-9]\\d)\\d{3}$";

    private FormatosMexico() {
    }
}
