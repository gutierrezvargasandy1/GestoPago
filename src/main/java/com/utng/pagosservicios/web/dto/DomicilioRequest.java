package com.utng.pagosservicios.web.dto;

import com.utng.pagosservicios.dominio.cliente.Domicilio;
import com.utng.pagosservicios.util.Texto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Domicilio del cliente (registro y edicion del perfil). El numero interior es opcional. */
public record DomicilioRequest(
        @NotBlank(message = "Escribe la calle")
        @Size(max = 150, message = "La calle es demasiado larga (máximo 150 caracteres)")
        String calle,

        @NotBlank(message = "Escribe el número exterior (o S/N)")
        @Size(max = 20, message = "El número exterior es demasiado largo (máximo 20 caracteres)")
        String numeroExterior,

        @Size(max = 20, message = "El número interior es demasiado largo (máximo 20 caracteres)")
        String numeroInterior,

        @NotBlank(message = "Escribe la colonia")
        @Size(max = 120, message = "La colonia es demasiado larga (máximo 120 caracteres)")
        String colonia,

        @NotBlank(message = "Escribe el código postal")
        @Pattern(regexp = FormatosMexico.CODIGO_POSTAL, message = "El código postal tiene 5 dígitos")
        String codigoPostal,

        @NotBlank(message = "Escribe el municipio o alcaldía")
        @Size(max = 120, message = "El municipio es demasiado largo (máximo 120 caracteres)")
        String municipio,

        @NotBlank(message = "Elige el estado")
        @Size(max = 60, message = "Estado inválido")
        String estado) {

    public DomicilioRequest {
        calle = Texto.limpiar(calle);
        numeroExterior = Texto.limpiar(numeroExterior);
        numeroInterior = Texto.opcional(numeroInterior);
        colonia = Texto.limpiar(colonia);
        codigoPostal = Texto.limpiar(codigoPostal);
        municipio = Texto.limpiar(municipio);
        estado = Texto.limpiar(estado);
    }

    public Domicilio aDominio() {
        return new Domicilio(calle, numeroExterior, numeroInterior, colonia, codigoPostal, municipio, estado);
    }
}
