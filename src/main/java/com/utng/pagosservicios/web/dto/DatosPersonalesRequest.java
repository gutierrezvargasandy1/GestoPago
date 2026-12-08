package com.utng.pagosservicios.web.dto;

import com.utng.pagosservicios.dominio.cliente.DatosPersonales;
import com.utng.pagosservicios.util.Enmascarar;
import com.utng.pagosservicios.util.Texto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * Identificacion y contacto del cliente: se usa en el registro y al editar el
 * perfil. El constructor normaliza (mayusculas, espacios, lada +52) antes de que
 * se validen las anotaciones; la coherencia entre CURP, RFC y fecha de
 * nacimiento la revisa el servicio.
 */
public record DatosPersonalesRequest(
        @NotBlank(message = "Escribe tu nombre o nombres")
        @Size(max = 60, message = "El nombre es demasiado largo (máximo 60 caracteres)")
        @Pattern(regexp = FormatosMexico.NOMBRE, message = "El nombre solo puede tener letras y espacios")
        String nombres,

        @NotBlank(message = "Escribe tu primer apellido")
        @Size(max = 60, message = "El primer apellido es demasiado largo (máximo 60 caracteres)")
        @Pattern(regexp = FormatosMexico.NOMBRE, message = "El primer apellido solo puede tener letras y espacios")
        String primerApellido,

        @Size(max = 60, message = "El segundo apellido es demasiado largo (máximo 60 caracteres)")
        @Pattern(regexp = FormatosMexico.NOMBRE, message = "El segundo apellido solo puede tener letras y espacios")
        String segundoApellido,

        @NotNull(message = "La fecha de nacimiento es obligatoria")
        @Past(message = "La fecha de nacimiento debe ser anterior a hoy")
        LocalDate fechaNacimiento,

        @NotBlank(message = "La CURP es obligatoria")
        @Pattern(regexp = FormatosMexico.CURP,
                message = "La CURP tiene 18 caracteres con el formato oficial, por ejemplo GUVA040512HGTTRNA9")
        String curp,

        @NotBlank(message = "El RFC es obligatorio")
        @Pattern(regexp = FormatosMexico.RFC,
                message = "El RFC de persona física tiene 13 caracteres: 4 letras, tu fecha AAMMDD y la homoclave")
        String rfc,

        @NotBlank(message = "El teléfono es obligatorio")
        @Pattern(regexp = FormatosMexico.TELEFONO, message = "El teléfono debe tener 10 dígitos")
        String telefono) {

    public DatosPersonalesRequest {
        nombres = Texto.limpiar(nombres);
        primerApellido = Texto.limpiar(primerApellido);
        segundoApellido = Texto.opcional(segundoApellido);
        curp = Texto.clave(curp);
        rfc = Texto.clave(rfc);
        telefono = Texto.telefono(telefono);
    }

    public DatosPersonales aDominio() {
        return new DatosPersonales(nombres, primerApellido, segundoApellido, fechaNacimiento, curp, rfc, telefono);
    }

    /** CURP, RFC y telefono no deben terminar completos en un log. */
    @Override
    public String toString() {
        return "DatosPersonalesRequest[nombres=" + nombres + ", curp=" + Enmascarar.ultimos(curp)
                + ", rfc=" + Enmascarar.ultimos(rfc) + ", telefono=" + Enmascarar.ultimos(telefono) + "]";
    }
}
