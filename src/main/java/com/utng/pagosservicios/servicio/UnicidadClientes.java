package com.utng.pagosservicios.servicio;

import com.utng.pagosservicios.repositorio.ClienteRepository;
import com.utng.pagosservicios.servicio.excepcion.CodigoError;
import com.utng.pagosservicios.servicio.excepcion.ConflictoException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

import java.util.Locale;

/**
 * Un correo, una CURP y un RFC pertenecen a una sola cuenta. Se revisa antes de
 * guardar para dar un mensaje claro; si dos registros llegan al mismo tiempo, el
 * indice UNIQUE de la base es el que decide y aqui se traduce su error.
 */
@Component
public class UnicidadClientes {

    private final ClienteRepository clientes;

    public UnicidadClientes(ClienteRepository clientes) {
        this.clientes = clientes;
    }

    /** @param clienteId el cliente que edita sus datos, o null en un registro nuevo */
    public void exigirLibres(String curp, String rfc, Long clienteId) {
        boolean curpOcupada = clienteId == null ? clientes.existsByCurp(curp) : clientes.existsByCurpAndIdNot(curp, clienteId);
        if (curpOcupada) {
            throw curpOcupada();
        }
        boolean rfcOcupado = clienteId == null ? clientes.existsByRfc(rfc) : clientes.existsByRfcAndIdNot(rfc, clienteId);
        if (rfcOcupado) {
            throw rfcOcupado();
        }
    }

    /** Traduce la violacion de un indice UNIQUE de cliente al conflicto que corresponde. */
    public ConflictoException conflicto(DataIntegrityViolationException e) {
        String detalle = String.valueOf(e.getMostSpecificCause().getMessage()).toLowerCase(Locale.ROOT);
        if (detalle.contains("uk_cliente_curp")) {
            return curpOcupada();
        }
        if (detalle.contains("uk_cliente_rfc")) {
            return rfcOcupado();
        }
        return new ConflictoException(CodigoError.USUARIO_YA_REGISTRADO, "Ese correo ya está registrado.");
    }

    private static ConflictoException curpOcupada() {
        return new ConflictoException(CodigoError.CURP_YA_REGISTRADA, "Ya existe una cuenta con esa CURP.");
    }

    private static ConflictoException rfcOcupado() {
        return new ConflictoException(CodigoError.RFC_YA_REGISTRADO, "Ya existe una cuenta con ese RFC.");
    }
}
