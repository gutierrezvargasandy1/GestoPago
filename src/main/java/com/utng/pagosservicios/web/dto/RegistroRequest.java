package com.utng.pagosservicios.web.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.utng.pagosservicios.servicio.RegistroService.NuevoCliente;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Alta de un cliente. Solo trae lo que el cliente puede decidir: activo,
 * pagos habilitados, saldo y limite los fija el servidor. Cualquier campo extra
 * ("activo", "saldo"...) se rechaza con 400 (fail-on-unknown-properties).
 *
 * <p>El usuario es el correo electronico. Como en cualquier gestor de pagos se
 * piden datos de identificacion (nombre, fecha de nacimiento, CURP, RFC),
 * telefono y domicilio. Sin aceptar los terminos y condiciones no se crea la cuenta.
 */
public record RegistroRequest(
        @JsonAlias("usuario")
        @NotBlank(message = "El correo es obligatorio")
        @Size(max = 100, message = "El correo es demasiado largo (máximo 100 caracteres)")
        @Email(message = "Escribe un correo electrónico válido")
        @Pattern(regexp = "^[^\\s@]+@[^\\s@]+\\.[^\\s@]{2,}$", message = "Escribe un correo electrónico válido")
        String correo,

        @NotBlank(message = "La contraseña es obligatoria")
        @Size(min = 8, max = 72, message = "La contraseña debe tener entre 8 y 72 caracteres")
        @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).+$",
                message = "La contraseña debe incluir al menos una letra y un número")
        String password,

        @NotNull(message = "Faltan tus datos personales")
        @Valid
        DatosPersonalesRequest datosPersonales,

        @NotNull(message = "Falta tu domicilio")
        @Valid
        DomicilioRequest domicilio,

        @NotNull(message = "Debes aceptar los términos y condiciones")
        @AssertTrue(message = "Debes aceptar los términos y condiciones")
        Boolean aceptaTerminos) {

    public NuevoCliente aNuevoCliente() {
        return new NuevoCliente(correo, password, datosPersonales.aDominio(), domicilio.aDominio());
    }

    /** El toString generado de un record imprimiria la contrasena. */
    @Override
    public String toString() {
        return "RegistroRequest[correo=" + correo + ", password=****, datosPersonales=" + datosPersonales
                + ", aceptaTerminos=" + aceptaTerminos + "]";
    }
}
