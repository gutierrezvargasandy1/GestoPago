package com.utng.pagosservicios.dominio.cliente;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/**
 * Domicilio del cliente. Se guarda en la misma tabla (columnas domicilio_*).
 * El estado se guarda con su nombre oficial (ver {@link EntidadFederativa}).
 */
@Embeddable
public class Domicilio {

    @Column(name = "domicilio_calle", length = 150)
    private String calle;

    @Column(name = "domicilio_numero_exterior", length = 20)
    private String numeroExterior;

    @Column(name = "domicilio_numero_interior", length = 20)
    private String numeroInterior;

    @Column(name = "domicilio_colonia", length = 120)
    private String colonia;

    @Column(name = "domicilio_codigo_postal", length = 5)
    private String codigoPostal;

    @Column(name = "domicilio_municipio", length = 120)
    private String municipio;

    @Column(name = "domicilio_estado", length = 60)
    private String estado;

    protected Domicilio() {
        // requerido por JPA
    }

    public Domicilio(String calle, String numeroExterior, String numeroInterior, String colonia,
                     String codigoPostal, String municipio, String estado) {
        this.calle = calle;
        this.numeroExterior = numeroExterior;
        this.numeroInterior = numeroInterior;
        this.colonia = colonia;
        this.codigoPostal = codigoPostal;
        this.municipio = municipio;
        this.estado = estado;
    }

    /** Todos los datos obligatorios presentes (el numero interior es opcional). */
    public boolean completo() {
        return lleno(calle) && lleno(numeroExterior) && lleno(colonia) && lleno(codigoPostal)
                && lleno(municipio) && lleno(estado);
    }

    private static boolean lleno(String valor) {
        return valor != null && !valor.isBlank();
    }

    public String getCalle() {
        return calle;
    }

    public String getNumeroExterior() {
        return numeroExterior;
    }

    public String getNumeroInterior() {
        return numeroInterior;
    }

    public String getColonia() {
        return colonia;
    }

    public String getCodigoPostal() {
        return codigoPostal;
    }

    public String getMunicipio() {
        return municipio;
    }

    public String getEstado() {
        return estado;
    }
}
