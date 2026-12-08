package com.utng.pagosservicios.web.dto;

import com.utng.pagosservicios.dominio.cliente.Cliente;
import com.utng.pagosservicios.dominio.cliente.Domicilio;
import com.utng.pagosservicios.servicio.PerfilService.Perfil;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

/**
 * Perfil del cliente autenticado. usuario y correo son el mismo dato (las cuentas
 * creadas antes del registro con correo conservan su usuario anterior).
 * modoDemostracion avisa a las apps que las compras no van a GestoPago.
 * datosCompletos es false en cuentas creadas antes de pedir CURP, RFC,
 * telefono y domicilio: la app les pide completarlos.
 */
public record PerfilResponse(String usuario, String correo, String nombre, String nombres, String primerApellido,
                             String segundoApellido, LocalDate fechaNacimiento, String curp, String rfc,
                             String telefono, DomicilioInfo domicilio, boolean datosCompletos, Instant clienteDesde,
                             boolean dosPasosActivo, boolean pagosHabilitados, String terminosVersion,
                             Instant terminosAceptadosEn, boolean modoDemostracion, SesionInfo sesion,
                             List<CuentaInfo> cuentas) {

    public record DomicilioInfo(String calle, String numeroExterior, String numeroInterior, String colonia,
                                String codigoPostal, String municipio, String estado) {

        static DomicilioInfo de(Domicilio d) {
            return d == null ? null : new DomicilioInfo(d.getCalle(), d.getNumeroExterior(), d.getNumeroInterior(),
                    d.getColonia(), d.getCodigoPostal(), d.getMunicipio(), d.getEstado());
        }
    }

    public record SesionInfo(String plataforma, Instant iniciadaEn, Instant expiraEn, long minutosInactividad) {
    }

    public record CuentaInfo(String numero, String saldo, String estado, String limiteDiario) {
    }

    public static PerfilResponse de(Perfil perfil) {
        Cliente cliente = perfil.cliente();
        return new PerfilResponse(
                cliente.getUsuario(),
                cliente.getUsuario(),
                cliente.getNombre(),
                cliente.getNombres(),
                cliente.getPrimerApellido(),
                cliente.getSegundoApellido(),
                cliente.getFechaNacimiento(),
                cliente.getCurp(),
                cliente.getRfc(),
                cliente.getTelefono(),
                DomicilioInfo.de(cliente.getDomicilio()),
                cliente.datosCompletos(),
                cliente.getCreadoEn(),
                cliente.isTotpActivo(),
                cliente.puedePagar(),
                cliente.getTerminosVersion(),
                cliente.getTerminosAceptadosEn(),
                perfil.modoDemostracion(),
                perfil.sesion().map(s -> new SesionInfo(s.plataforma().name(), s.creadaEn(), s.expiraEn(),
                        perfil.minutosInactividad())).orElse(null),
                perfil.cuentas().stream().map(c -> new CuentaInfo(c.getNumero(), c.getSaldo().toPlainString(),
                        c.getEstado().name(), c.getLimiteDiario().toPlainString())).toList());
    }
}
